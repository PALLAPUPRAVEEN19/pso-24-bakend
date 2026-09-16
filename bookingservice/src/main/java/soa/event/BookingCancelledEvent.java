package soa.event;

public class BookingCancelledEvent {

    private Long bookingId;

    public BookingCancelledEvent() {}

    public BookingCancelledEvent(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }
}
