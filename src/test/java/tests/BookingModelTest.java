
package tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;
import models.Booking;
import models.BookingResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BookingDataFactory;

public class BookingModelTest extends BaseBookingTest {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingModelTest.class);

    private static final ObjectMapper objectMapper =
            new ObjectMapper();

    @Test(groups = {"regression"})
    public void testBookingSerialization()
            throws Exception {

        logger.info("Validating POJO serialization");

        Booking booking =
                BookingDataFactory.createBookingModel();

        String json =
                objectMapper.writeValueAsString(booking);

        JsonNode jsonNode =
                objectMapper.readTree(json);

        Assert.assertEquals(
                jsonNode.get("firstname").asText(),
                booking.getFirstname());

        Assert.assertEquals(
                jsonNode.get("lastname").asText(),
                booking.getLastname());

        Assert.assertEquals(
                jsonNode.get("totalprice").asInt(),
                booking.getTotalprice());

        Assert.assertEquals(
                jsonNode.get("depositpaid").asBoolean(),
                booking.isDepositpaid());

        Assert.assertEquals(
                jsonNode.get("bookingdates")
                        .get("checkin").asText(),
                booking.getBookingdates().getCheckin());

        Assert.assertEquals(
                jsonNode.get("bookingdates")
                        .get("checkout").asText(),
                booking.getBookingdates().getCheckout());

        Assert.assertEquals(
                jsonNode.get("additionalneeds").asText(),
                booking.getAdditionalneeds());

        logger.info("POJO serialization validated");
    }

    @Test(groups = {"regression"})
    public void testBookingDeserialization()
            throws Exception {

        logger.info("Validating POJO deserialization");

        String json = """
                {
                    "firstname": "Automation",
                    "lastname": "Tester",
                    "totalprice": 350,
                    "depositpaid": true,
                    "bookingdates": {
                        "checkin": "2027-01-10",
                        "checkout": "2027-01-15"
                    },
                    "additionalneeds": "Breakfast"
                }
                """;

        Booking booking =
                objectMapper.readValue(
                        json, Booking.class);

        Assert.assertEquals(
                booking.getFirstname(), "Automation");

        Assert.assertEquals(
                booking.getLastname(), "Tester");

        Assert.assertEquals(
                booking.getTotalprice(), 350);

        Assert.assertTrue(
                booking.isDepositpaid());

        Assert.assertEquals(
                booking.getBookingdates().getCheckin(),
                "2027-01-10");

        Assert.assertEquals(
                booking.getBookingdates().getCheckout(),
                "2027-01-15");

        Assert.assertEquals(
                booking.getAdditionalneeds(),
                "Breakfast");

        logger.info("POJO deserialization validated");
    }

    @Test(groups = {"smoke", "regression"})
    public void testCreateBookingUsingPojo() {

        logger.info("Creating booking using POJO");

        Booking booking =
                BookingDataFactory.createBookingModel();

        BookingResponse response =
                createTrackedBooking(booking)
                        .then()
                        .statusCode(200)
                        .contentType(ContentType.JSON)
                        .extract()
                        .as(BookingResponse.class);

        Assert.assertTrue(
                response.getBookingid() > 0);

        assertBookingMatches(
                response.getBooking(), booking);

        logger.info(
                "POJO booking creation validated");
    }

    @Test(groups = {"regression"})
    public void testRetrieveBookingUsingPojo() {

        logger.info("Retrieving booking as POJO");

        Booking expectedBooking =
                BookingDataFactory.createBookingModel();

        int bookingId =
                createTestBooking(expectedBooking);

        Booking actualBooking =
                bookingClient.getBookingById(bookingId)
                        .then()
                        .statusCode(200)
                        .contentType(ContentType.JSON)
                        .extract()
                        .as(Booking.class);

        assertBookingMatches(
                actualBooking, expectedBooking);

        logger.info(
                "POJO booking retrieval validated");
    }

    @Test(groups = {"regression", "e2e"})
    public void testUpdateBookingUsingPojo() {

        logger.info("Updating booking using POJO");

        Booking booking =
                BookingDataFactory.createBookingModel();

        int bookingId = createTestBooking(booking);

        booking.setTotalprice(950);
        booking.setDepositpaid(false);
        booking.setAdditionalneeds("Dinner");

        Booking updatedBooking =
                bookingClient.updateBooking(
                                bookingId,
                                booking,
                                getToken())
                        .then()
                        .statusCode(200)
                        .contentType(ContentType.JSON)
                        .extract()
                        .as(Booking.class);

        assertBookingMatches(
                updatedBooking, booking);

        Booking retrievedBooking =
                bookingClient.getBookingById(bookingId)
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(Booking.class);

        assertBookingMatches(
                retrievedBooking, booking);

        logger.info(
                "POJO booking update validated");
    }

    private void assertBookingMatches(
            Booking actual, Booking expected) {

        Assert.assertNotNull(actual);
        Assert.assertNotNull(actual.getBookingdates());

        Assert.assertEquals(
                actual.getFirstname(),
                expected.getFirstname(),
                "Firstname mismatch");

        Assert.assertEquals(
                actual.getLastname(),
                expected.getLastname(),
                "Lastname mismatch");

        Assert.assertEquals(
                actual.getTotalprice(),
                expected.getTotalprice(),
                "Total price mismatch");

        Assert.assertEquals(
                actual.isDepositpaid(),
                expected.isDepositpaid(),
                "Deposit status mismatch");

        Assert.assertEquals(
                actual.getBookingdates().getCheckin(),
                expected.getBookingdates().getCheckin(),
                "Check-in date mismatch");

        Assert.assertEquals(
                actual.getBookingdates().getCheckout(),
                expected.getBookingdates().getCheckout(),
                "Check-out date mismatch");

        Assert.assertEquals(
                actual.getAdditionalneeds(),
                expected.getAdditionalneeds(),
                "Additional needs mismatch");
    }
}
