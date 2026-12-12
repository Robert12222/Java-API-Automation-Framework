
package tests;

import clients.BookingClient;
import io.restassured.response.Response;
import models.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.TokenManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;

public abstract class BaseBookingTest {

    private static final Logger logger =
            LoggerFactory.getLogger(BaseBookingTest.class);

    protected final BookingClient bookingClient =
            new BookingClient();

    private final ThreadLocal<String> authToken =
            new ThreadLocal<>();

    private final ThreadLocal<List<Integer>> bookingIds =
            ThreadLocal.withInitial(ArrayList::new);

    @BeforeMethod(alwaysRun = true)
    public void setUpBookingTest() {

        bookingIds.get().clear();

        authToken.set(TokenManager.getToken());

        logger.info("Booking test setup completed");
    }

    protected String getToken() {
        return authToken.get();
    }

    // Map-based booking creation
    protected Response createTrackedBooking(
            Map<String, Object> bookingData) {

        return trackBookingResponse(
                bookingClient.createBooking(bookingData));
    }

    // POJO-based booking creation
    protected Response createTrackedBooking(
            Booking booking) {

        return trackBookingResponse(
                bookingClient.createBooking(booking));
    }

    private Response trackBookingResponse(
            Response response) {

        response.then()
                
                .statusCode(200);

        Integer bookingId =
                response.jsonPath().getObject(
                        "bookingid", Integer.class);

        if (bookingId != null && bookingId > 0) {

            bookingIds.get().add(bookingId);

            logger.info(
                    "Tracking booking ID: {}", bookingId);
        }

        response.then()
                .body("bookingid", greaterThan(0));

        return response;
    }

    // Map-based test booking
    protected int createTestBooking(
            Map<String, Object> bookingData) {

        return createTrackedBooking(bookingData)
                .jsonPath()
                .getInt("bookingid");
    }

    // POJO-based test booking
    protected int createTestBooking(
            Booking booking) {

        return createTrackedBooking(booking)
                .jsonPath()
                .getInt("bookingid");
    }

    protected void markBookingDeleted(int bookingId) {

        bookingIds.get().remove(
                Integer.valueOf(bookingId));
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUpBookingTest(ITestResult result) {

        List<String> cleanupFailures = new ArrayList<>();

        try {

            for (Integer bookingId : bookingIds.get()) {

                try {

                    Response response =
                            bookingClient.deleteBooking(
                                    bookingId, getToken());

                    int statusCode = response.statusCode();

                    if (statusCode == 201 ||
                            statusCode == 404) {

                        logger.info(
                                "Booking cleanup completed: {}",
                                bookingId);

                    } else {

                        cleanupFailures.add(
                                "Booking " + bookingId
                                        + ": HTTP " + statusCode);
                    }

                } catch (Exception e) {

                    cleanupFailures.add(
                            "Booking " + bookingId
                                    + ": "
                                    + e.getClass().getSimpleName());
                }
            }

        } finally {

            bookingIds.remove();
            authToken.remove();
        }

        if (!cleanupFailures.isEmpty()) {

            AssertionError cleanupError =
                    new AssertionError(
                            "Booking cleanup failed: "
                                    + cleanupFailures);

            logger.error(
                    "Booking cleanup failed: {}",
                    cleanupFailures);

            if (result.getThrowable() != null) {

                result.getThrowable()
                        .addSuppressed(cleanupError);

            } else {

                throw cleanupError;
            }
        }
    }
}
