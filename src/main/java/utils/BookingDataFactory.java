
package utils;

import models.Booking;
import models.BookingDates;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public final class BookingDataFactory {

    private BookingDataFactory() {
        // Prevent instantiation
    }

    public static Booking createBookingModel() {

        String uniqueId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        LocalDate checkIn =
                LocalDate.now().plusDays(7);

        LocalDate checkOut =
                checkIn.plusDays(5);

        BookingDates bookingDates = new BookingDates(
                checkIn.toString(),
                checkOut.toString()
        );

        return new Booking(
                "Automation-" + uniqueId,
                "Tester",
                250,
                true,
                bookingDates,
                "Breakfast"
        );
    }

    public static Map<String, Object> createValidBooking() {

        Booking booking = createBookingModel();

        return Map.of(
                "firstname", booking.getFirstname(),
                "lastname", booking.getLastname(),
                "totalprice", booking.getTotalprice(),
                "depositpaid", booking.isDepositpaid(),
                "bookingdates", Map.of(
                        "checkin",
                        booking.getBookingdates().getCheckin(),
                        "checkout",
                        booking.getBookingdates().getCheckout()
                ),
                "additionalneeds",
                booking.getAdditionalneeds()
        );
    }
}
