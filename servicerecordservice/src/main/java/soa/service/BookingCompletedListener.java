package soa.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import soa.entity.ServiceRecord;
import soa.repository.ServiceRecordRepository;

@Service
public class BookingCompletedListener {

    private static final Logger logger = LoggerFactory.getLogger(BookingCompletedListener.class);

    private final ServiceRecordRepository repository;

    public BookingCompletedListener(ServiceRecordRepository repository) {
        this.repository = repository;
    }

    // Method to mark booking records completed
    public void completeBooking(Long bookingId) {

        try {
            logger.info("📥 Completing booking ID: {}", bookingId);

            List<ServiceRecord> records = repository.findByBookingId(bookingId);

            if (records.isEmpty()) {
                logger.info("No records found for booking ID: {}", bookingId);
                return;
            }

            for (ServiceRecord record : records) {
                if (!"COMPLETED".equals(record.getStatus())) {
                    record.setStatus("COMPLETED");
                    repository.save(record);

                    logger.info("✅ Record {} marked COMPLETED", record.getRecordId());
                }
            }

        } catch (Exception ex) {
            logger.error("❌ Error completing booking: {}", ex.getMessage(), ex);
        }
    }
}