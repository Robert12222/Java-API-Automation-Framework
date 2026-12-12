package tests;

import clients.BookingClient;
import io.restassured.http.ContentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.util.UUID;

import static org.hamcrest.Matchers.*;

public class BookingTest {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingTest.class);

    private final BookingClient bookingClient =
            new BookingClient();

    @Test(groups = {"smoke", "regression"})
    public void testGetAllBookings() {

        logger.info("Validating retrieval of all bookings");

        bookingClient.getAllBookings()
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", instanceOf(java.util.List.class));

        logger.info("All bookings retrieved successfully");
    }

    @Test(groups = {"regression"})
    public void testBookingIdsArePositiveIntegers() {

        logger.info("Validating booking IDs");

        bookingClient.getAllBookings()
                .then()
                
                .statusCode(200)
                .body("bookingid",
                        everyItem(allOf(
                                instanceOf(Integer.class),
                                greaterThan(0))));

        logger.info("Booking IDs validated successfully");
    }

    @Test(groups = {"regression"})
    public void testBookingResponseHeaders() {

        logger.info("Validating booking response headers");

        bookingClient.getAllBookings()
                .then()
                
                .statusCode(200)
                .header("Content-Type",
                        containsString("application/json"));

        logger.info("Response headers validated successfully");
    }

    @Test(groups = {"regression"})
    public void testGetBookingWithInvalidId() {

        logger.info("Validating invalid booking ID");

        bookingClient.getBookingById(-1)
                .then()
                
                .statusCode(404);

        logger.info("Invalid booking ID validated successfully");
    }

    @Test(groups = {"regression"})
    public void testFilterBookingsWithNonExistentName() {

        logger.info("Validating non-existent booking search");

        String uniqueName =
                "Automation-" + UUID.randomUUID();

        bookingClient.getBookingsByName(
                        uniqueName, "NonExistent")
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", empty());

        logger.info("Non-existent booking search validated");
    }
}
