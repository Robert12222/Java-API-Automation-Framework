package tests;

import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.http.ContentType;
import models.Booking;
import models.BookingResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.BookingDataFactory;
import utils.JsonDataLoader;

import java.util.UUID;

import static io.restassured.module.jsv.JsonSchemaValidator
        .matchesJsonSchemaInClasspath;

public class DataDrivenBookingTest extends BaseBookingTest {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    DataDrivenBookingTest.class);

    @DataProvider(name = "bookingData")
    public Object[][] bookingData() {

        return JsonDataLoader.loadTestData(
                "testdata/booking-test-data.json");
    }

    @Test(
            dataProvider = "bookingData",
            groups = {"regression", "data-driven"}
    )
    public void testCreateBookingWithMultipleDatasets(
            String scenario,
            JsonNode dataset) {

        logger.info(
                "Executing booking scenario: {}", scenario);

        Booking expectedBooking =
                BookingDataFactory.createBookingModel();

        String uniqueId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        expectedBooking.setFirstname(
                dataset.required("firstname").asText()
                        + "-" + uniqueId);

        expectedBooking.setLastname(
                dataset.required("lastname").asText());

        expectedBooking.setTotalprice(
                dataset.required("totalprice").asInt());

        expectedBooking.setDepositpaid(
                dataset.required("depositpaid").asBoolean());

        expectedBooking.setAdditionalneeds(
                dataset.required("additionalneeds").asText());

        BookingResponse response =
                createTrackedBooking(expectedBooking)
                        .then()
                        
                        .statusCode(200)
                        .contentType(ContentType.JSON)
                        .body(matchesJsonSchemaInClasspath(
                                "schemas/create-booking-schema.json"))
                        .extract()
                        .as(BookingResponse.class);

        Assert.assertTrue(
                response.getBookingid() > 0,
                "Invalid booking ID");

        assertBookingMatches(
                response.getBooking(),
                expectedBooking);

        Booking retrievedBooking =
                bookingClient.getBookingById(
                                response.getBookingid())
                        .then()
                        
                        .statusCode(200)
                        .contentType(ContentType.JSON)
                        .body(matchesJsonSchemaInClasspath(
                                "schemas/booking-schema.json"))
                        .extract()
                        .as(Booking.class);

        assertBookingMatches(
                retrievedBooking,
                expectedBooking);

        logger.info(
                "Booking scenario passed: {}", scenario);
    }

    private void assertBookingMatches(
            Booking actual,
            Booking expected) {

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
