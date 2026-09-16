package soa.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "service_record")
public class ServiceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Long recordId;

    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "vehicle_id")
    private Long vehicleId;

    @Column(name = "technician_id")
    private Long technicianId;

    @Column(name = "work_performed", columnDefinition = "TEXT")
    private String workPerformed;

    @Column(name = "parts_used", columnDefinition = "TEXT")
    private String partsUsed;

    @Column(name = "service_details", columnDefinition = "TEXT")
    private String serviceDetails;

    @Column(name = "service_date")
    private LocalDate serviceDate;

    @Column(name = "technician_name")
    private String technicianName;

    @Column(name = "status")
    private String status;

    @Column(name = "mileage")
    private String mileage;

    public ServiceRecord() {}

    public ServiceRecord(Long recordId, Long bookingId, Long vehicleId, Long technicianId,
                         String workPerformed, String partsUsed, String serviceDetails,
                         LocalDate serviceDate, String technicianName, String status) {
        this.recordId = recordId;
        this.bookingId = bookingId;
        this.vehicleId = vehicleId;
        this.technicianId = technicianId;
        this.workPerformed = workPerformed;
        this.partsUsed = partsUsed;
        this.serviceDetails = serviceDetails;
        this.serviceDate = serviceDate;
        this.technicianName = technicianName;
        this.status = status;
    }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }

    public Long getTechnicianId() { return technicianId; }
    public void setTechnicianId(Long technicianId) { this.technicianId = technicianId; }

    public String getWorkPerformed() { return workPerformed; }
    public void setWorkPerformed(String workPerformed) { this.workPerformed = workPerformed; }

    public String getPartsUsed() { return partsUsed; }
    public void setPartsUsed(String partsUsed) { this.partsUsed = partsUsed; }

    public String getServiceDetails() { return serviceDetails; }
    public void setServiceDetails(String serviceDetails) { this.serviceDetails = serviceDetails; }

    public LocalDate getServiceDate() { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }

    public String getTechnicianName() { return technicianName; }
    public void setTechnicianName(String technicianName) { this.technicianName = technicianName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMileage() { return mileage; }
    public void setMileage(String mileage) { this.mileage = mileage; }
}