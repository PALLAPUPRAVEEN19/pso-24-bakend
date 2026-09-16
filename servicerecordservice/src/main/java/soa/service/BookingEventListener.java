package soa.service;

import java.time.LocalDate;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import soa.entity.ServiceRecord;
import soa.repository.ServiceRecordRepository;

@Service
public class BookingEventListener {

    private static final Logger logger = LoggerFactory.getLogger(BookingEventListener.class);

    private final ServiceRecordRepository repository;

    public BookingEventListener(ServiceRecordRepository repository) {
        this.repository = repository;
    }

    // Service record creation method
    public ServiceRecord createServiceRecord(Map<String, Object> message) {

        if (!message.containsKey("bookingId")) {
            return null;
        }

        try {
            Long bookingId = Long.valueOf(message.get("bookingId").toString());
            String vehicleNumber = message.getOrDefault("vehicleNumber", "N/A").toString();
            String serviceType = message.getOrDefault("serviceType", "General Service").toString();
            String dateStr = (String) message.get("date");

            logger.info("📥 Processing booking ID: {}", bookingId);

            ServiceRecord record = new ServiceRecord();
            record.setBookingId(bookingId);
            record.setVehicleId(101L);
            record.setServiceDetails("Service created: " + serviceType);

            try {
                record.setServiceDate(dateStr != null ? LocalDate.parse(dateStr) : LocalDate.now());
            } catch (Exception e) {
                record.setServiceDate(LocalDate.now());
            }

            record.setTechnicianName("Assigned Technician");
            record.setStatus("PENDING");

            ServiceRecord saved = repository.save(record);

            logger.info("✅ ServiceRecord created with ID: {}", saved.getRecordId());

            return saved;

        } catch (Exception ex) {
            logger.error("❌ Error processing booking: {}", ex.getMessage(), ex);
            return null;
        }
    }
}