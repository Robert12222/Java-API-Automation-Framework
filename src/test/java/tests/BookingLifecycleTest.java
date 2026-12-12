
package tests;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;
import utils.BookingDataFactory;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;

public class BookingLifecycleTest extends BaseBookingTest {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingLifecycleTest.class);

    @Test(groups = {"e2e", "regression"})
    public void testCompleteBookingLifecycle() {

        logger.info("Starting complete CRUD lifecycle");

        // CREATE
        Map<String, Object> originalData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(originalData);

        // READ
        bookingClient.getBookingById(bookingId)
                .then()
                
                .statusCode(200)
                .body("$", equalTo(originalData));

        // UPDATE - PUT
        Map<String, Object> updatedData =
                new HashMap<>(originalData);

        updatedData.put("totalprice", 600);
        updatedData.put("additionalneeds", "Dinner");

        bookingClient.updateBooking(
                        bookingId, updatedData, getToken())
                .then()
                
                .statusCode(200)
                .body("$", equalTo(updatedData));

        // PARTIAL UPDATE - PATCH
        Map<String, Object> partialData = Map.of(
                "totalprice", 850,
                "depositpaid", false
        );

        updatedData.putAll(partialData);

        bookingClient.partiallyUpdateBooking(
                        bookingId, partialData, getToken())
                .then()
                
                .statusCode(200)
                .body("$", equalTo(updatedData));

        // VERIFY UPDATED DATA
        bookingClient.getBookingById(bookingId)
                .then()
                
                .statusCode(200)
                .body("$", equalTo(updatedData));

        // DELETE
        bookingClient.deleteBooking(
                        bookingId, getToken())
                .then()
                
                .statusCode(201);

        // VERIFY DELETION
        bookingClient.getBookingById(bookingId)
                .then()
                
                .statusCode(404);

        markBookingDeleted(bookingId);

        logger.info(
                "Complete CRUD lifecycle validated successfully");
    }
}
