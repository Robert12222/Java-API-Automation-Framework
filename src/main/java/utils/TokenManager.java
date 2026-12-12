package utils;

import clients.AuthClient;
import config.ApiConfig;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TokenManager {

    private static final Logger logger =
            LoggerFactory.getLogger(TokenManager.class);

    private TokenManager() {
        // Prevent instantiation
    }

    public static String getToken() {

        logger.info("Requesting authentication token");

        AuthClient authClient = new AuthClient();

        Response response = authClient.authenticate(
                ApiConfig.getUsername(),
                ApiConfig.getPassword());

        if (response.statusCode() != 200) {

            throw new IllegalStateException(
                    "Authentication failed. HTTP status: "
                            + response.statusCode());
        }

        String token;

        try {

            token = response.jsonPath().getString("token");

        } catch (RuntimeException exception) {

            throw new IllegalStateException(
                    "Unable to extract authentication token");
        }

        if (token == null || token.isBlank()) {

            throw new IllegalStateException(
                    "Authentication token is missing or empty");
        }

        logger.info(
                "Authentication token obtained successfully");

        return token;
    }
}