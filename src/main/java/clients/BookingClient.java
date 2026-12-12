
package clients;

import config.RequestSpecFactory;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookingClient {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingClient.class);

    private RequestSpecification authenticatedRequest(
            String token) {

        RequestSpecification request = given()
                .spec(RequestSpecFactory.createRequestSpec());

        if (token != null) {
            request.cookie("token", token);
        }

        return request;
    }

    public Response getAllBookings() {

        logger.info("Retrieving all booking IDs");

        return given()
                .spec(RequestSpecFactory.createRequestSpec())
                .when()
                .get("/booking");
    }

    public Response getBookingById(int bookingId) {

        logger.info(
                "Retrieving booking with ID: {}", bookingId);

        return given()
                .spec(RequestSpecFactory.createRequestSpec())
                .pathParam("id", bookingId)
                .when()
                .get("/booking/{id}");
    }

    public Response getBookingsByName(
            String firstName, String lastName) {

        logger.info("Retrieving bookings using name filters");

        return given()
                .spec(RequestSpecFactory.createRequestSpec())
                .queryParam("firstname", firstName)
                .queryParam("lastname", lastName)
                .when()
                .get("/booking");
    }

    public Response createBooking(
            Map<String, Object> bookingData) {

        return sendCreateRequest(bookingData);
    }

    public Response createBooking(Booking booking) {

        return sendCreateRequest(booking);
    }

    private Response sendCreateRequest(Object bookingData) {

        logger.info("Creating a new booking");

        return given()
                .spec(RequestSpecFactory.createRequestSpec())
                .body(bookingData)
                .when()
                .post("/booking");
    }

    public Response updateBooking(
            int bookingId,
            Map<String, Object> bookingData,
            String token) {

        return sendUpdateRequest(
                bookingId, bookingData, token);
    }

    public Response updateBooking(
            int bookingId,
            Booking booking,
            String token) {

        return sendUpdateRequest(
                bookingId, booking, token);
    }

    private Response sendUpdateRequest(
            int bookingId,
            Object bookingData,
            String token) {

        logger.info(
                "Updating booking with ID: {}", bookingId);

        return authenticatedRequest(token)
                .pathParam("id", bookingId)
                .body(bookingData)
                .when()
                .put("/booking/{id}");
    }

    public Response partiallyUpdateBooking(
            int bookingId,
            Map<String, Object> bookingData,
            String token) {

        logger.info(
                "Partially updating booking with ID: {}",
                bookingId);

        return authenticatedRequest(token)
                .pathParam("id", bookingId)
                .body(bookingData)
                .when()
                .patch("/booking/{id}");
    }

    public Response deleteBooking(
            int bookingId, String token) {

        logger.info(
                "Deleting booking with ID: {}", bookingId);

        return authenticatedRequest(token)
                .pathParam("id", bookingId)
                .when()
                .delete("/booking/{id}");
    }
}
