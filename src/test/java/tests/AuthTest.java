package tests;

import clients.AuthClient;
import config.ApiConfig;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.TokenManager;

public class AuthTest {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthTest.class);

    private final AuthClient authClient =
            new AuthClient();

    @Test(groups = {"smoke", "regression"})
    public void testSuccessfulAuthentication() {

        logger.info("Validating successful authentication");

        Response response = authClient.authenticate(
                ApiConfig.getUsername(),
                ApiConfig.getPassword());

        assertAuthenticationResponse(response);

        String token =
                response.jsonPath().getString("token");

        Assert.assertTrue(
                token != null && !token.isBlank(),
                "Authentication token was missing or empty");

        Assert.assertTrue(
                response.jsonPath().get("reason") == null,
                "Successful authentication returned an error");

        logger.info("Authentication validated successfully");
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {

        return new Object[][] {

                {
                    "invalid_user",
                    "${VALID_PASSWORD}"
                },
                {
                    "${VALID_USERNAME}",
                    "incorrect_password"
                },
                {
                    "",
                    "${VALID_PASSWORD}"
                },
                {
                    "${VALID_USERNAME}",
                    ""
                }
        };
    }

    @Test(
            dataProvider = "invalidCredentials",
            groups = {"regression"}
    )
    public void testInvalidAuthentication(
            String username, String password) {

        logger.info("Validating invalid authentication");

        String resolvedUsername =
                resolveCredential(username);

        String resolvedPassword =
                resolveCredential(password);

        Response response = authClient.authenticate(
                resolvedUsername,
                resolvedPassword);

        assertAuthenticationResponse(response);

        Assert.assertTrue(
                "Bad credentials".equals(
                        response.jsonPath().getString("reason")),
                "Unexpected authentication error reason");

        Assert.assertTrue(
                response.jsonPath().get("token") == null,
                "Invalid credentials returned an unexpected token");

        logger.info("Invalid credentials rejected successfully");
    }

    @Test(groups = {"regression"})
    public void testTokenManager() {

        logger.info("Validating token manager");

        String token = TokenManager.getToken();

        Assert.assertTrue(
                token != null && !token.isBlank(),
                "Authentication token was missing or empty");

        logger.info("Token manager validated successfully");
    }

    private void assertAuthenticationResponse(
            Response response) {

        Assert.assertEquals(
                response.statusCode(),
                200,
                "Unexpected authentication status code");

        Assert.assertTrue(
                response.contentType() != null
                        && response.contentType()
                        .contains("application/json"),
                "Unexpected authentication content type");
    }

    private String resolveCredential(String value) {

        return switch (value) {

            case "${VALID_USERNAME}" ->
                    ApiConfig.getUsername();

            case "${VALID_PASSWORD}" ->
                    ApiConfig.getPassword();

            default -> value;
        };
    }
}