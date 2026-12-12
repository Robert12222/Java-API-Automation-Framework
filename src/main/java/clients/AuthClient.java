
package clients;

import config.RequestSpecFactory;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthClient {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthClient.class);

    public Response authenticate(
            String username, String password) {

        logger.info("Sending authentication request");

        Map<String, String> credentials = Map.of(
                "username", username,
                "password", password
        );

        return given()
                .spec(RequestSpecFactory.createRequestSpec())
                .body(credentials)
                .when()
                .post("/auth");
    }
}
