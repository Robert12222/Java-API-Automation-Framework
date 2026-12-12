package tests;

import clients.AuthClient;
import com.fasterxml.jackson.databind.JsonNode;
import config.ApiConfig;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.JsonDataLoader;

import static io.restassured.module.jsv.JsonSchemaValidator
        .matchesJsonSchemaInClasspath;

public class DataDrivenAuthTest {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    DataDrivenAuthTest.class);

    private final AuthClient authClient =
            new AuthClient();

    @DataProvider(name = "authData")
    public Object[][] authData() {

        return JsonDataLoader.loadTestData(
                "testdata/auth-test-data.json");
    }

    @Test(
            dataProvider = "authData",
            groups = {"regression", "data-driven", "auth"}
    )
    public void testAuthenticationWithMultipleDatasets(
            String scenario,
            JsonNode dataset) {

        logger.info(
                "Executing authentication scenario: {}",
                scenario);

        String username = resolveCredential(
                dataset.required("username").asText());

        String password = resolveCredential(
                dataset.required("password").asText());

        boolean expectedSuccess =
                dataset.required("expectedSuccess").asBoolean();

        Response response =
                authClient.authenticate(username, password);

        Assert.assertEquals(
                response.statusCode(),
                200,
                "Unexpected authentication status code");

        Assert.assertTrue(
                response.contentType() != null
                        && response.contentType()
                        .contains("application/json"),
                "Unexpected authentication content type");

        if (expectedSuccess) {

            Assert.assertTrue(
                    matchesJsonSchemaInClasspath(
                            "schemas/auth-schema.json")
                            .matches(response.asString()),
                    "Authentication success schema mismatch");

            String token =
                    response.jsonPath().getString("token");

            Assert.assertTrue(
                    token != null && !token.isBlank(),
                    "Authentication token was missing or empty");

        } else {

            Assert.assertTrue(
                    matchesJsonSchemaInClasspath(
                            "schemas/auth-error-schema.json")
                            .matches(response.asString()),
                    "Authentication error schema mismatch");

            Assert.assertTrue(
                    "Bad credentials".equals(
                            response.jsonPath().getString("reason")),
                    "Unexpected authentication error reason");

            Assert.assertTrue(
                    response.jsonPath().get("token") == null,
                    "Invalid credentials returned an unexpected token");
        }

        logger.info(
                "Authentication scenario passed: {}",
                scenario);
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