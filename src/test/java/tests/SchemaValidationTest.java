
package tests;

import clients.AuthClient;
import config.ApiConfig;
import io.restassured.http.ContentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BookingDataFactory;

import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator
        .matchesJsonSchemaInClasspath;

public class SchemaValidationTest extends BaseBookingTest {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    SchemaValidationTest.class);

    private final AuthClient authClient =
            new AuthClient();

    private static final String BOOKING_SCHEMA =
            "schemas/booking-schema.json";

    private static final String CREATE_BOOKING_SCHEMA =
            "schemas/create-booking-schema.json";

    private static final String BOOKING_LIST_SCHEMA =
            "schemas/booking-list-schema.json";

    private static final String AUTH_SCHEMA =
            "schemas/auth-schema.json";

    private static final String AUTH_ERROR_SCHEMA =
            "schemas/auth-error-schema.json";

    @Test(groups = {"regression", "schema"})
    public void testBookingListSchema() {

        logger.info("Validating booking list schema");

        bookingClient.getAllBookings()
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(
                        BOOKING_LIST_SCHEMA));

        logger.info("Booking list schema validated");
    }

    @Test(groups = {"regression", "schema"})
    public void testGetBookingSchema() {

        logger.info("Validating individual booking schema");

        int bookingId = createTestBooking(
                BookingDataFactory.createBookingModel());

        bookingClient.getBookingById(bookingId)
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(
                        BOOKING_SCHEMA));

        logger.info("Individual booking schema validated");
    }

    @Test(groups = {"regression", "schema"})
    public void testCreateBookingSchema() {

        logger.info("Validating create booking schema");

        createTrackedBooking(
                BookingDataFactory.createBookingModel())
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(
                        CREATE_BOOKING_SCHEMA));

        logger.info("Create booking schema validated");
    }

    @Test(groups = {"regression", "schema"})
    public void testUpdateBookingSchema() {

        logger.info("Validating PUT response schema");

        int bookingId = createTestBooking(
                BookingDataFactory.createBookingModel());

        bookingClient.updateBooking(
                        bookingId,
                        BookingDataFactory.createBookingModel(),
                        getToken())
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(
                        BOOKING_SCHEMA));

        logger.info("PUT response schema validated");
    }

    @Test(groups = {"regression", "schema"})
    public void testPartialUpdateBookingSchema() {

        logger.info("Validating PATCH response schema");

        int bookingId = createTestBooking(
                BookingDataFactory.createBookingModel());

        bookingClient.partiallyUpdateBooking(
                        bookingId,
                        Map.of("totalprice", 800),
                        getToken())
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(
                        BOOKING_SCHEMA));

        logger.info("PATCH response schema validated");
    }

    @Test(groups = {"regression", "schema"})
    public void testSuccessfulAuthenticationSchema() {

        logger.info("Validating authentication schema");

        var response = authClient.authenticate(
                ApiConfig.getUsername(),
                ApiConfig.getPassword());

        Assert.assertEquals(response.statusCode(), 200);

        Assert.assertTrue(
                matchesJsonSchemaInClasspath(AUTH_SCHEMA)
                        .matches(response.asString()),
                "Authentication response violated schema");

        logger.info("Authentication schema validated");
    }

    @Test(groups = {"regression", "schema"})
    public void testFailedAuthenticationSchema() {

        logger.info("Validating authentication error schema");

        var response = authClient.authenticate(
                "invalid_user",
                "invalid_password");

        Assert.assertEquals(response.statusCode(), 200);

        Assert.assertTrue(
                matchesJsonSchemaInClasspath(AUTH_ERROR_SCHEMA)
                        .matches(response.asString()),
                "Authentication error violated schema");

        logger.info("Authentication error schema validated");
    }

    @Test(groups = {"regression", "schema"})
    public void testInvalidBookingSchemaRejected() {

        logger.info("Validating schema rejection behaviour");

        String validJson = """
                {
                    "firstname": "Automation",
                    "lastname": "Tester",
                    "totalprice": 250,
                    "depositpaid": true,
                    "bookingdates": {
                        "checkin": "2027-01-10",
                        "checkout": "2027-01-15"
                    },
                    "additionalneeds": "Breakfast"
                }
                """;

        String invalidJson = """
                {
                    "firstname": "Automation",
                    "lastname": "Tester",
                    "totalprice": "250",
                    "depositpaid": true,
                    "bookingdates": {
                        "checkin": "2027-01-10",
                        "checkout": "2027-01-15"
                    },
                    "additionalneeds": "Breakfast"
                }
                """;

        Assert.assertTrue(
                matchesJsonSchemaInClasspath(BOOKING_SCHEMA)
                        .matches(validJson),
                "Valid JSON should satisfy booking schema");

        Assert.assertFalse(
                matchesJsonSchemaInClasspath(BOOKING_SCHEMA)
                        .matches(invalidJson),
                "Invalid JSON should be rejected");

        logger.info(
                "Schema rejection behaviour validated");
    }
}
