package soa.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import soa.dto.BillDTO;
import soa.entity.Bill;
import soa.exception.ResourceNotFoundException;
import soa.repository.BillRepository;

@Service
public class BillingService {

    private static final Logger logger = LoggerFactory.getLogger(BillingService.class);

    private final BillRepository repository;
    private final soa.client.BookingClient bookingClient;

    @org.springframework.beans.factory.annotation.Autowired
    public BillingService(BillRepository repository, soa.client.BookingClient bookingClient) {
        this.repository = repository;
        this.bookingClient = bookingClient;
    }

    public BillingService(BillRepository repository) {
        this(repository, null);
    }

    public Bill createBill(BillDTO dto) {
        logger.info("[BillingService] Creating bill for booking ID: {}", dto.getBookingId());
        Bill bill = new Bill();
        bill.setBookingId(dto.getBookingId());
        bill.setRecordId(dto.getRecordId());
        bill.setCustomerName(dto.getCustomerName());
        bill.setVehicleNumber(dto.getVehicleNumber());
        bill.setAmount(dto.getAmount());
        bill.setStatus(dto.getStatus() != null ? dto.getStatus() : "PENDING");
        bill.setGeneratedDate(dto.getGeneratedDate() != null ? dto.getGeneratedDate() : LocalDate.now());
        Bill saved = repository.save(bill);
        logger.info("[BillingService] Bill saved with ID: {}", saved.getBillId());
        return saved;
    }

    public List<Bill> getAllBills(String email, String role, String jwtToken) {
        logger.info("[BillingService] Fetching bills for email: {}, role: {}", email, role);
        if (role != null) {
            String normalizedRole = role.toUpperCase().replace("ROLE_", "");
            if ("ADMIN".equals(normalizedRole)) {
                return repository.findAll();
            } else if ("CUSTOMER".equals(normalizedRole) || "USER".equals(normalizedRole) || "TECHNICIAN".equals(normalizedRole)) {
                if (bookingClient != null && jwtToken != null) {
                    List<java.util.Map<String, Object>> userBookings = bookingClient.getUserBookings(jwtToken);
                    List<Long> bookingIds = userBookings.stream()
                            .map(b -> b.get("id"))
                            .filter(id -> id != null)
                            .map(id -> Long.valueOf(id.toString()))
                            .toList();
                    if (!bookingIds.isEmpty()) {
                        return repository.findByBookingIdIn(bookingIds);
                    }
                    return java.util.Collections.emptyList();
                }
                return java.util.Collections.emptyList();
            }
        }
        return repository.findAll();
    }

    public List<Bill> getAllBills() {
        return getAllBills(null, "ADMIN", null);
    }


    public Bill getBillById(Long id) {
        logger.info("[BillingService] Fetching bill with ID: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));
    }

    public List<Bill> getBillsByBookingId(Long bookingId) {
        logger.info("[BillingService] Fetching bills for booking ID: {}", bookingId);
        return repository.findByBookingId(bookingId);
    }

    public Bill updateBillStatus(Long id, String status) {
        logger.info("[BillingService] Updating bill ID: {} status to: {}", id, status);
        Bill bill = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));
        bill.setStatus(status);
        Bill saved = repository.save(bill);
        logger.info("[BillingService] Bill ID: {} status updated to: {}", id, status);
        return saved;
    }

    public Bill processPayment(Long id) {
        logger.info("[BillingService] Processing payment for bill ID: {}", id);
        Bill bill = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));
        if ("PAID".equalsIgnoreCase(bill.getStatus())) {
            throw new soa.exception.BadRequestException("Bill with id: " + id + " is already paid");
        }
        bill.setStatus("PAID");
        Bill saved = repository.save(bill);
        logger.info("[BillingService] Bill ID: {} payment completed (status = PAID)", id);
        return saved;
    }
}