package com.mathverse.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Reads the optional webcam helper (attention-tracker/tracker.py, which uses Google MediaPipe).
 * The helper answers http://localhost:5050/status with JSON such as
 * {"state":"LOOKING","tooClose":false,"blinks":12,"yawns":0,"drowsyEvents":0,"movementSum":3.2,"movementSamples":40}
 * States: LOOKING, EYES_AWAY, HEAD_TURNED, EYES_CLOSED, NO_FACE. No video ever reaches Java.
 *
 * A background thread asks every 0.4 s and keeps simple per-round numbers:
 *   - look-aways: eyes away / head turned / no face for 2+ seconds = 1 event
 *   - too-close warnings: face too close to the screen for 3+ seconds = 1 event
 *   - % of time looking at the screen
 *   - blinks, yawns, drowsy events, restlessness (head movement) since the round started
 * If the helper is not running, the state stays "OFF" and the game works as normal.
 *
 * Concepts: threads, volatile fields (safe to read from another thread), HTTP + JSON, exception handling.
 */
public class WebcamTracker {

    private static final String HELPER_URL = "http://localhost:5050";
    private static final String STATUS_URL = HELPER_URL + "/status";
    private static final long LOOK_AWAY_MS = 2000;
    private static final long TOO_CLOSE_MS = 3000;
    private static final long POLL_MS = 400;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(300)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    // volatile = written by the tracker thread, read by the JavaFX thread; always the newest value
    private volatile boolean running = false;
    private volatile boolean everConnected = false;
    private volatile String state = "OFF";
    private volatile boolean tooClose = false;
    private volatile int lookAwayEvents = 0;
    private volatile int tooCloseEvents = 0;
    private volatile int pollsWithFace = 0;
    private volatile int pollsLooking = 0;
    private volatile JsonNode latest = null;   // the newest JSON from the helper
    private volatile int questionPolls = 0;    // polls with a face since the current question appeared
    private volatile int questionLooking = 0;

    // Counter values when the round started (the helper's counters keep growing).
    private JsonNode atStart = null;

    // Only used by the tracker thread
    private long awaySince = 0;
    private boolean awayCounted = false;
    private long closeSince = 0;
    private boolean closeCounted = false;

    /** Asks the helper to switch the camera ON, then keeps reading its status. */
    public void start() {
        running = true;
        Thread thread = new Thread(() -> {
            sendCommand("/start");
            while (running) {
                update(fetch());
                try {
                    Thread.sleep(POLL_MS);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    /** Stops reading and asks the helper to switch the camera OFF (the camera light goes out). */
    public void stop() {
        running = false;
        Thread thread = new Thread(() -> sendCommand("/stop"));
        thread.setDaemon(true);
        thread.start();
    }

    private void sendCommand(String path) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(HELPER_URL + path))
                    .timeout(Duration.ofMillis(500))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            http.send(request, HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) {
            // helper not running: nothing to switch
        }
    }

    private JsonNode fetch() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(STATUS_URL))
                    .timeout(Duration.ofMillis(500))
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            return mapper.readTree(response.body());
        } catch (Exception e) {
            return null; // helper not running: that is fine
        }
    }

    private void update(JsonNode json) {
        String helperState = json == null ? "OFF" : json.path("state").asText("OFF");
        // PAUSED = camera still switching on, NO_CAMERA = no webcam: treat both as "off".
        if (json == null || helperState.equals("PAUSED") || helperState.equals("NO_CAMERA")) {
            state = "OFF";
            return;
        }
        everConnected = true; // the camera really is analysing this round
        if (atStart == null) {
            atStart = json; // first answer of this round = starting point for the counters
        }
        latest = json;
        state = json.path("state").asText("OFF");
        tooClose = json.path("tooClose").asBoolean(false);
        long now = System.currentTimeMillis();

        // Look-away: not looking at the screen for 2 seconds or more
        boolean away = state.equals("EYES_AWAY") || state.equals("HEAD_TURNED") || state.equals("NO_FACE");
        if (away) {
            if (awaySince == 0) {
                awaySince = now;
                awayCounted = false;
            }
            if (!awayCounted && now - awaySince >= LOOK_AWAY_MS) {
                lookAwayEvents++;
                awayCounted = true;
            }
        } else {
            awaySince = 0;
        }

        // Too close to the screen for 3 seconds or more
        if (tooClose) {
            if (closeSince == 0) {
                closeSince = now;
                closeCounted = false;
            }
            if (!closeCounted && now - closeSince >= TOO_CLOSE_MS) {
                tooCloseEvents++;
                closeCounted = true;
            }
        } else {
            closeSince = 0;
        }

        // Share of time looking at the screen: whole round, and the current question.
        // (NO_FACE counts as "not looking" for the question, but is left out of the round share.)
        questionPolls++;
        if (state.equals("LOOKING")) {
            questionLooking++;
        }
        if (!state.equals("NO_FACE")) {
            pollsWithFace++;
            if (state.equals("LOOKING")) {
                pollsLooking++;
            }
        }
    }

    /** How much a helper counter grew since the round started. */
    private double sinceStart(String field) {
        JsonNode now = latest;
        JsonNode start = atStart;
        if (now == null || start == null) {
            return 0;
        }
        return now.path(field).asDouble(0) - start.path(field).asDouble(0);
    }

    /** Called when a new question appears: restart the per-question counting. */
    public void startQuestion() {
        questionPolls = 0;
        questionLooking = 0;
    }

    /** % of the current question spent looking at the screen, or null if the camera is not working. */
    public Double getQuestionLookingPercent() {
        if (!everConnected || state.equals("OFF") || questionPolls == 0) {
            return null;
        }
        return questionLooking * 100.0 / questionPolls;
    }

    public boolean isEverConnected() { return everConnected; }
    public String getState() { return state; }
    public boolean isTooClose() { return tooClose; }
    public int getLookAwayEvents() { return lookAwayEvents; }
    public int getTooCloseEvents() { return tooCloseEvents; }
    public int getBlinks() { return (int) sinceStart("blinks"); }
    public int getYawns() { return (int) sinceStart("yawns"); }
    public int getDrowsyEvents() { return (int) sinceStart("drowsyEvents"); }

    /** Percent of the time the child was looking at the screen (100 if no data). */
    public double getLookingPercent() {
        return pollsWithFace == 0 ? 100 : pollsLooking * 100.0 / pollsWithFace;
    }

    /** Head movement 0-100: average movement per half second (as a part of face width) x 250. */
    public int getRestlessness() {
        double samples = sinceStart("movementSamples");
        if (samples <= 0) {
            return 0;
        }
        return (int) Math.min(100, Math.round(sinceStart("movementSum") / samples * 250));
    }
}
