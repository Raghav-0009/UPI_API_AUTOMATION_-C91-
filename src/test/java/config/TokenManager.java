package config;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;

public class TokenManager {

    private static String access_token;

    public static String getToken() {
        if (access_token == null) {
            access_token = generateToken();
        }
        return access_token;
    }

    private static String generateToken() {
        // Environment switching happens automatically inside these ConfigManager calls
        String baseUrl = ConfigManager.getBaseUrl();
        String authEndpoint = ConfigManager.getAuthEndpoint();
        String email = ConfigManager.getAuthEmail();
        String password = ConfigManager.getAuthPassword();

        if (baseUrl == null || authEndpoint == null || email == null || password == null) {
            throw new RuntimeException("CRITICAL: Auth properties are missing! Check config.properties.");
        }

        Map<String, String> authPayload = new HashMap<>();
        authPayload.put("email", email);
        authPayload.put("password", password);

        System.out.println("🔑 Authenticating on Environment: " + ConfigManager.getProperty("target.env").toUpperCase());

        Response response = RestAssured.given()
                .baseUri(baseUrl)
                .contentType("application/json")
                .body(authPayload)
                .when()
                .post(authEndpoint);

        if (response.statusCode() != 200 && response.statusCode() != 201) {
            throw new RuntimeException("Auth failed! URL: " + baseUrl + " | Status: " + response.statusCode());
        }

        // Extracting token from Header
        String fetchedToken = response.header("LOGIN_TOKEN");

        if (fetchedToken == null || fetchedToken.isEmpty()) {
            throw new RuntimeException("LOGIN_TOKEN missing from response headers!");
        }

        System.out.println("=== AUTHENTICATION SUCCESSFUL ===");
        return fetchedToken;
    }
}