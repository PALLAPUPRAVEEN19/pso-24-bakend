package soa.event;

public class BookingCreatedEvent {

    private Long bookingId;
    private String userEmail;
    private String vehicleNumber;
    private String serviceType;
    private String date;

    public BookingCreatedEvent() {}

    public BookingCreatedEvent(Long bookingId, String userEmail, String vehicleNumber, String serviceType, String date) {
        this.bookingId = bookingId;
        this.userEmail = userEmail;
        this.vehicleNumber = vehicleNumber;
        this.serviceType = serviceType;
        this.date = date;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
