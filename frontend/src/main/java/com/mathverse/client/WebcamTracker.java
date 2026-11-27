package com.mathverse.client;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Reads the optional webcam helper (attention-tracker/tracker.py, which uses Google MediaPipe).
 * The helper analyses the camera on this computer and answers http://localhost:5050/status with
 * {"state":"LOOKING"}, {"state":"AWAY"} or {"state":"NO_FACE"}. No video ever reaches Java.
 *
 * A background thread asks for the state every 0.4 s. If the student looks away (or leaves)
 * for 2 seconds or more, that counts as ONE look-away event.
 * If the helper is not running, everything simply stays "OFF" and the game works as normal.
 *
 * Concepts: threads, volatile fields (safe to read from another thread), HTTP + JSON, exception handling.
 */
public class WebcamTracker {

    private static final String STATUS_URL = "http://localhost:5050/status";
    private static final long LOOK_AWAY_MS = 2000;
    private static final long POLL_MS = 400;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(300)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    // volatile = written by the tracker thread, read by the JavaFX thread; always see the newest value
    private volatile boolean running = false;
    private volatile boolean everConnected = false;
    private volatile String state = "OFF";
    private volatile int lookAwayEvents = 0;

    private long awaySince = 0;          // only used by the tracker thread
    private boolean countedThisAway = false;

    public void start() {
        running = true;
        Thread thread = new Thread(() -> {
            while (running) {
                updateState(fetchState());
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

    public void stop() {
        running = false;
    }

    private String fetchState() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(STATUS_URL))
                    .timeout(Duration.ofMillis(500))
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            everConnected = true;
            return mapper.readTree(response.body()).path("state").asText("OFF");
        } catch (Exception e) {
            return "OFF"; // helper not running: that is fine
        }
    }

    private void updateState(String newState) {
        state = newState;
        boolean away = newState.equals("AWAY") || newState.equals("NO_FACE");
        long now = System.currentTimeMillis();
        if (away) {
            if (awaySince == 0) {
                awaySince = now;
                countedThisAway = false;
            }
            if (!countedThisAway && now - awaySince >= LOOK_AWAY_MS) {
                lookAwayEvents++;
                countedThisAway = true;
            }
        } else {
            awaySince = 0;
        }
    }

    public boolean isEverConnected() { return everConnected; }
    public String getState() { return state; }
    public int getLookAwayEvents() { return lookAwayEvents; }
}
