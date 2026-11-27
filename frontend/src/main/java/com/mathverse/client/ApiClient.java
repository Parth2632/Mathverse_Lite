package com.mathverse.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mathverse.client.model.DashboardData;
import com.mathverse.client.model.QuestionData;
import com.mathverse.client.model.QuestionResultData;
import com.mathverse.client.model.SaveResult;
import com.mathverse.client.model.SessionResultData;
import com.mathverse.client.model.SettingsData;
import com.mathverse.client.model.TopicMasteryData;
import com.mathverse.client.model.UserInfo;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The ONLY class that talks to the backend. Every HTTP call lives here.
 * Concepts: REST over HTTP, JSON with Jackson, exception handling (try/catch),
 * Platform.runLater (showing an Alert safely from any thread).
 *
 * If the backend is not running, the HTTP call throws an IOException (connection refused).
 * We catch it, show a friendly Alert and return null, so the app never crashes.
 */
public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080/api";

    private final HttpClient http;
    private final ObjectMapper mapper;

    public ApiClient() {
        http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        mapper = new ObjectMapper();
        // Ignore JSON fields we have no Java field for (e.g. "id"), instead of failing.
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /** POST /api/login. Returns the user, or null if the login is wrong or the server is down. */
    public UserInfo login(String username, String password) {
        try {
            Map<String, String> body = new HashMap<>();
            body.put("username", username);
            body.put("password", password);

            HttpResponse<String> response = post("/login", mapper.writeValueAsString(body));
            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), UserInfo.class);
            }
            return null; // 401 = wrong username/password
        } catch (IOException | InterruptedException e) {
            showServerDownAlert();
            return null;
        }
    }

    /**
     * POST /api/register. Returns the new user, or null if the server is down.
     * Throws RegistrationFailedException with the server's message if the data is not accepted.
     */
    public UserInfo register(String username, String password, String role, String childUsername)
            throws RegistrationFailedException {
        try {
            Map<String, String> body = new HashMap<>();
            body.put("username", username);
            body.put("password", password);
            body.put("role", role);
            body.put("childUsername", childUsername);

            HttpResponse<String> response = post("/register", mapper.writeValueAsString(body));
            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), UserInfo.class);
            }
            // The server sends {"error":"..."}; readTree lets us read one field without a class.
            String message = mapper.readTree(response.body()).path("error").asText("Sign-up failed.");
            throw new RegistrationFailedException(message);
        } catch (IOException | InterruptedException e) {
            showServerDownAlert();
            return null;
        }
    }

    /** GET /api/questions/next?level=N&studentId=X (the server uses BKT to choose the topic) */
    public QuestionData getNextQuestion(int level, Long studentId) {
        try {
            HttpResponse<String> response = get("/questions/next?level=" + level + "&studentId=" + studentId);
            return mapper.readValue(response.body(), QuestionData.class);
        } catch (IOException | InterruptedException e) {
            showServerDownAlert();
            return null;
        }
    }

    /** POST /api/sessions. Returns the rewards, or null if it could not be saved. */
    public SaveResult saveSession(SessionResultData result) {
        try {
            HttpResponse<String> response = post("/sessions", mapper.writeValueAsString(result));
            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), SaveResult.class);
            }
            return null;
        } catch (IOException | InterruptedException e) {
            showServerDownAlert();
            return null;
        }
    }

    /** GET /api/students/{id}/dashboard */
    public DashboardData getDashboard(Long studentId) {
        try {
            HttpResponse<String> response = get("/students/" + studentId + "/dashboard");
            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), DashboardData.class);
            }
            return null;
        } catch (IOException | InterruptedException e) {
            showServerDownAlert();
            return null;
        }
    }

    /** GET /api/students/{id}/mastery - BKT mastery of every topic, or null. */
    public List<TopicMasteryData> getMastery(Long studentId) {
        try {
            HttpResponse<String> response = get("/students/" + studentId + "/mastery");
            if (response.statusCode() == 200) {
                // A List<...> needs a TypeReference so Jackson knows the type of the items.
                return mapper.readValue(response.body(), new TypeReference<List<TopicMasteryData>>() { });
            }
            return null;
        } catch (IOException | InterruptedException e) {
            showServerDownAlert();
            return null;
        }
    }

    /** GET /api/sessions/{id}/questions - one round, question by question, or null. */
    public List<QuestionResultData> getQuestions(Long sessionId) {
        try {
            HttpResponse<String> response = get("/sessions/" + sessionId + "/questions");
            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<QuestionResultData>>() { });
            }
            return null;
        } catch (IOException | InterruptedException e) {
            showServerDownAlert();
            return null;
        }
    }

    /** GET /api/students/{id}/settings, or null. */
    public SettingsData getSettings(Long studentId) {
        try {
            HttpResponse<String> response = get("/students/" + studentId + "/settings");
            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), SettingsData.class);
            }
            return null;
        } catch (IOException | InterruptedException e) {
            showServerDownAlert();
            return null;
        }
    }

    /** PUT /api/students/{id}/settings. Returns true if the server saved them. */
    public boolean saveSettings(Long studentId, SettingsData settings) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + "/students/" + studentId + "/settings"))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(settings)))
                    .build();
            return http.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
        } catch (IOException | InterruptedException e) {
            showServerDownAlert();
            return false;
        }
    }

    // ----- small helpers so each method above stays short -----

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .GET()
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String json) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void showServerDownAlert() {
        // UI objects may only be touched on the JavaFX Application Thread.
        // Some API calls run on a background thread, so Platform.runLater() hands
        // this code to the JavaFX thread to run "as soon as it can". Safe from any thread.
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Server not reachable");
            alert.setHeaderText("Cannot connect to the MathVerse server");
            alert.setContentText("Please start the backend first (mvnw spring-boot:run) and try again.");
            alert.show();
        });
    }
}
