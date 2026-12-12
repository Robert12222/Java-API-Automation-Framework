
package tests;

import config.RequestSpecFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class HealthCheckTest {

    private static final Logger logger =
            LoggerFactory.getLogger(HealthCheckTest.class);

    @Test(groups = {"smoke", "regression"})
    public void testApiHealthCheck() {

        logger.info("Executing API health check");

        given()
                .spec(RequestSpecFactory.createRequestSpec())
                

        .when()
                .get("/ping")

        .then()
                
                .statusCode(201)
                .body(equalTo("Created"));

        logger.info("API health check completed successfully");
    }
}
