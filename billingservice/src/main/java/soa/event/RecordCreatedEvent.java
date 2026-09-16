package soa.event;

import java.time.LocalDate;

public class RecordCreatedEvent {

    private Long recordId;
    private Long bookingId;
    private Long vehicleId;
    private String serviceDetails;
    private LocalDate serviceDate;
    private String technicianName;
    private String status;

    public RecordCreatedEvent() {}

    public RecordCreatedEvent(Long recordId, Long bookingId, Long vehicleId, String serviceDetails,
                              LocalDate serviceDate, String technicianName, String status) {
        this.recordId = recordId;
        this.bookingId = bookingId;
        this.vehicleId = vehicleId;
        this.serviceDetails = serviceDetails;
        this.serviceDate = serviceDate;
        this.technicianName = technicianName;
        this.status = status;
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getServiceDetails() {
        return serviceDetails;
    }

    public void setServiceDetails(String serviceDetails) {
        this.serviceDetails = serviceDetails;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
