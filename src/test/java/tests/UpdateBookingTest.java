
package tests;

import io.restassured.http.ContentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;
import utils.BookingDataFactory;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;

public class UpdateBookingTest extends BaseBookingTest {

    private static final Logger logger =
            LoggerFactory.getLogger(UpdateBookingTest.class);

    @Test(groups = {"smoke", "regression"})
    public void testFullBookingUpdate() {

        logger.info("Validating full booking update");

        int bookingId = createTestBooking(
                BookingDataFactory.createValidBooking());

        Map<String, Object> updatedData =
                new HashMap<>(
                        BookingDataFactory.createValidBooking());

        updatedData.put("totalprice", 500);
        updatedData.put("additionalneeds", "Dinner");

        bookingClient.updateBooking(
                        bookingId, updatedData, getToken())
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", equalTo(updatedData));

        bookingClient.getBookingById(bookingId)
                .then()
                
                .statusCode(200)
                .body("$", equalTo(updatedData));

        logger.info("Full booking update validated");
    }

    @Test(groups = {"smoke", "regression"})
    public void testPartialBookingUpdate() {

        logger.info("Validating partial booking update");

        Map<String, Object> originalData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(originalData);

        Map<String, Object> partialData = Map.of(
                "totalprice", 750,
                "additionalneeds", "Airport transfer"
        );

        Map<String, Object> expectedData =
                new HashMap<>(originalData);

        expectedData.putAll(partialData);

        bookingClient.partiallyUpdateBooking(
                        bookingId, partialData, getToken())
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", equalTo(expectedData));

        bookingClient.getBookingById(bookingId)
                .then()
                
                .statusCode(200)
                .body("$", equalTo(expectedData));

        logger.info("Partial booking update validated");
    }

    @Test(groups = {"regression"})
    public void testUpdateWithoutAuthentication() {

        Map<String, Object> originalData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(originalData);

        bookingClient.updateBooking(
                        bookingId,
                        BookingDataFactory.createValidBooking(),
                        null)
                .then()
                
                .statusCode(403);

        bookingClient.getBookingById(bookingId)
                .then()
                .statusCode(200)
                .body("$", equalTo(originalData));
    }

    @Test(groups = {"regression"})
    public void testUpdateWithInvalidToken() {

        Map<String, Object> originalData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(originalData);

        bookingClient.updateBooking(
                        bookingId,
                        BookingDataFactory.createValidBooking(),
                        "invalid-token")
                .then()
                
                .statusCode(403);

        bookingClient.getBookingById(bookingId)
                .then()
                .statusCode(200)
                .body("$", equalTo(originalData));
    }

    @Test(groups = {"regression"})
    public void testPatchWithoutAuthentication() {

        Map<String, Object> originalData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(originalData);

        bookingClient.partiallyUpdateBooking(
                        bookingId,
                        Map.of("totalprice", 999),
                        null)
                .then()
                
                .statusCode(403);

        bookingClient.getBookingById(bookingId)
                .then()
                .statusCode(200)
                .body("$", equalTo(originalData));
    }

    @Test(groups = {"regression"})
    public void testPatchWithInvalidToken() {

        Map<String, Object> originalData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(originalData);

        bookingClient.partiallyUpdateBooking(
                        bookingId,
                        Map.of("totalprice", 999),
                        "invalid-token")
                .then()
                
                .statusCode(403);

        bookingClient.getBookingById(bookingId)
                .then()
                .statusCode(200)
                .body("$", equalTo(originalData));
    }
}
