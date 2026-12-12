
package tests;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;
import utils.BookingDataFactory;

import java.util.Map;

import static org.hamcrest.Matchers.*;

public class DeleteBookingTest extends BaseBookingTest {

    private static final Logger logger =
            LoggerFactory.getLogger(DeleteBookingTest.class);

    @Test(groups = {"smoke", "regression"})
    public void testDeleteBooking() {

        logger.info("Validating booking deletion");

        int bookingId = createTestBooking(
                BookingDataFactory.createValidBooking());

        bookingClient.deleteBooking(
                        bookingId, getToken())
                .then()
                
                .statusCode(201);

        bookingClient.getBookingById(bookingId)
                .then()
                
                .statusCode(404);

        markBookingDeleted(bookingId);

        logger.info("Booking deletion validated");
    }

    @Test(groups = {"regression"})
    public void testDeleteWithoutAuthentication() {

        Map<String, Object> originalData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(originalData);

        bookingClient.deleteBooking(bookingId, null)
                .then()
                
                .statusCode(403);

        bookingClient.getBookingById(bookingId)
                .then()
                .statusCode(200)
                .body("$", equalTo(originalData));
    }

    @Test(groups = {"regression"})
    public void testDeleteWithInvalidToken() {

        Map<String, Object> originalData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(originalData);

        bookingClient.deleteBooking(
                        bookingId, "invalid-token")
                .then()
                
                .statusCode(403);

        bookingClient.getBookingById(bookingId)
                .then()
                .statusCode(200)
                .body("$", equalTo(originalData));
    }
}
