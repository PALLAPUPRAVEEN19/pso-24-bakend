package soa.event;

public class BookingCompletedEvent {

    private Long bookingId;
    private String eventType = "BOOKING_COMPLETED";

    public BookingCompletedEvent() {}

    public BookingCompletedEvent(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
}
