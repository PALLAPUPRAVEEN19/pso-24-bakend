package soa.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import soa.client.RecordClient;
import soa.client.BillingClient;
import soa.dto.BookingRequestDTO;
import soa.entity.Booking;
import soa.exception.BadRequestException;
import soa.exception.ResourceNotFoundException;
import soa.repository.BookingRepository;

@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository repo;
    private final RecordClient recordClient;
    private final BillingClient billingClient;

    public BookingService(BookingRepository repo,
            RecordClient recordClient, BillingClient billingClient) {
        this.repo = repo;
        this.recordClient = recordClient;
        this.billingClient = billingClient;
    }

    public Booking createBooking(String email, BookingRequestDTO dto) {
        logger.info("[BookingService] Persisting booking for user: {}, vehicle: {}", email, dto.getVehicleNumber());

        if (repo.existsByVehicleNumberAndDate(dto.getVehicleNumber(), dto.getDate())) {
            logger.warn("[BookingService] Duplicate booking detected for vehicle: {} on date: {}",
                    dto.getVehicleNumber(), dto.getDate());
            throw new BadRequestException(
                    "Slot already booked for vehicle " + dto.getVehicleNumber() + " on " + dto.getDate());
        }

        Booking booking = new Booking();
        booking.setUserEmail(email);
        booking.setVehicleNumber(dto.getVehicleNumber());
        booking.setServiceType(dto.getServiceType());
        booking.setDate(dto.getDate());
        booking.setCustomerName(dto.getCustomerName());
        booking.setCustomerPhone(dto.getCustomerPhone());
        booking.setTimeSlot(dto.getTimeSlot());
        booking.setCost(dto.getCost());
        booking.setTechnicianId(dto.getTechnicianId());
        booking.setTechnicianName(dto.getTechnicianName());

        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            booking.setStatus(dto.getStatus());
        } else {
            booking.setStatus("Scheduled");
        }

        Booking savedBooking = repo.save(booking);
        logger.info("[BookingService] Booking saved with ID: {}", savedBooking.getId());
        return savedBooking;
    }

    public List<Booking> getAllBookings(String email, String role) {
        logger.info("[BookingService] Fetching bookings for email: {}, role: {}", email, role);
        if (role != null) {
            String normalizedRole = role.toUpperCase().replace("ROLE_", "");
            if ("ADMIN".equals(normalizedRole)) {
                return repo.findAll();
            } else if ("TECHNICIAN".equals(normalizedRole)) {
                List<Booking> byTechName = repo.findByTechnicianName(email);
                if (!byTechName.isEmpty()) {
                    return byTechName;
                }
                return repo.findByUserEmail(email);
            } else if ("CUSTOMER".equals(normalizedRole) || "USER".equals(normalizedRole)) {
                return repo.findByUserEmail(email);
            }
        }
        if (email != null && !email.isBlank()) {
            return repo.findByUserEmail(email);
        }
        return repo.findAll();
    }

    public List<Booking> getAllBookings() {
        return getAllBookings(null, "ADMIN");
    }


    public Booking updateBooking(Long id, BookingRequestDTO dto) {
        logger.info("[BookingService] Updating booking with ID: {}", id);

        Booking existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (dto.getVehicleNumber() != null) existing.setVehicleNumber(dto.getVehicleNumber());
        if (dto.getServiceType() != null) existing.setServiceType(dto.getServiceType());
        if (dto.getDate() != null) existing.setDate(dto.getDate());
        if (dto.getCustomerName() != null) existing.setCustomerName(dto.getCustomerName());
        if (dto.getCustomerPhone() != null) existing.setCustomerPhone(dto.getCustomerPhone());
        if (dto.getTimeSlot() != null) existing.setTimeSlot(dto.getTimeSlot());
        if (dto.getCost() != null) existing.setCost(dto.getCost());
        if (dto.getTechnicianId() != null) existing.setTechnicianId(dto.getTechnicianId());
        if (dto.getTechnicianName() != null) existing.setTechnicianName(dto.getTechnicianName());
        if (dto.getStatus() != null) existing.setStatus(dto.getStatus());

        Booking updated = repo.save(existing);
        logger.info("[BookingService] Booking ID: {} updated successfully", id);
        return updated;
    }

    public void deleteBooking(Long id) {
        logger.info("[BookingService] Deleting booking with ID: {}", id);

        Booking existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        try {
            var bills = billingClient.getBillsByBookingId(existing.getId(), null);
            if (bills != null) {
                for (var bill : bills) {
                    Object billIdObj = bill.get("billId");
                    if (billIdObj != null) {
                        Long billId = Long.valueOf(billIdObj.toString());
                        billingClient.updateBillStatus(billId, "CANCELLED", null);
                    }
                }
            }
        } catch (Exception e) {
            logger.warn(
                    "[BookingService] Could not update bill status synchronously for cancelled booking ID {}: {}",
                    id, e.getMessage());
        }

        repo.deleteById(id);
        logger.info("[BookingService] Booking ID: {} deleted successfully", id);
    }

    public Booking completeBooking(Long id, String jwtToken) {
        logger.info("[BookingService] Completing booking with ID: {}", id);

        Booking existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if ("COMPLETED".equalsIgnoreCase(existing.getStatus()) || "Completed".equalsIgnoreCase(existing.getStatus())) {
            throw new BadRequestException("Booking with id: " + id + " is already completed");
        }

        existing.setStatus("Completed");
        Booking completedBooking = repo.save(existing);
        logger.info("[BookingService] Booking ID: {} status set to Completed", id);

        Map<String, Object> recordPayload = new HashMap<>();
        recordPayload.put("bookingId", completedBooking.getId());
        recordPayload.put("vehicleId", 101L);
        recordPayload.put("serviceDetails", "Service history entry for " + completedBooking.getServiceType());
        recordPayload.put("workPerformed", "Performed " + completedBooking.getServiceType());
        recordPayload.put("partsUsed", "Standard service parts");
        recordPayload.put("serviceDate", completedBooking.getDate() != null ? completedBooking.getDate().toString()
                : LocalDate.now().toString());
        recordPayload.put("status", "Completed");
        if (completedBooking.getTechnicianId() != null) recordPayload.put("technicianId", completedBooking.getTechnicianId());
        if (completedBooking.getTechnicianName() != null) recordPayload.put("technicianName", completedBooking.getTechnicianName());

        try {
            logger.info("[BookingService] Triggering POST /api/records on servicerecordservice for booking ID: {}",
                    completedBooking.getId());
            recordClient.createRecord(recordPayload, jwtToken);
        } catch (Exception e) {
            logger.error("[BookingService] Downstream call to servicerecordservice failed for booking ID {}: {}", id,
                    e.getMessage(), e);
            throw new BadRequestException(
                    "Booking completed, but downstream service record creation failed: " + e.getMessage());
        }

        return completedBooking;
    }

    public Booking completeBooking(Long id) {
        return completeBooking(id, null);
    }
}