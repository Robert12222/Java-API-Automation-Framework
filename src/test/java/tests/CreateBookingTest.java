
package tests;

import io.restassured.http.ContentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;
import utils.BookingDataFactory;

import java.util.Map;

import static org.hamcrest.Matchers.*;

public class CreateBookingTest extends BaseBookingTest {

    private static final Logger logger =
            LoggerFactory.getLogger(CreateBookingTest.class);

    @Test(groups = {"smoke", "regression"})
    public void testCreateBooking() {

        logger.info("Validating successful booking creation");

        Map<String, Object> bookingData =
                BookingDataFactory.createValidBooking();

        createTrackedBooking(bookingData)
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("bookingid", greaterThan(0))
                .body("booking", equalTo(bookingData));

        logger.info("Booking created successfully");
    }

    @Test(groups = {"regression", "e2e"})
    public void testCreateAndRetrieveBooking() {

        logger.info("Validating booking data persistence");

        Map<String, Object> bookingData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(bookingData);

        bookingClient.getBookingById(bookingId)
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", equalTo(bookingData));

        logger.info("Booking persistence validated successfully");
    }

    @Test(groups = {"regression"})
    public void testFilterCreatedBookingByName() {

        logger.info("Validating booking search functionality");

        Map<String, Object> bookingData =
                BookingDataFactory.createValidBooking();

        int bookingId = createTestBooking(bookingData);

        bookingClient.getBookingsByName(
                        (String) bookingData.get("firstname"),
                        (String) bookingData.get("lastname"))
                .then()
                
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("bookingid", hasItem(bookingId));

        logger.info("Booking search validated successfully");
    }
}
