package soa.controller;

import java.security.Principal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import soa.dto.ApiResponse;
import soa.dto.BookingRequestDTO;
import soa.entity.Booking;
import soa.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private static final Logger logger = LoggerFactory.getLogger(BookingController.class);

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    // ✅ Create booking
    @PostMapping
    public ResponseEntity<ApiResponse<Booking>> createBooking(@Valid @RequestBody BookingRequestDTO dto,
                                                               Principal principal) {
        logger.info("POST /api/bookings — Creating booking for user: {}", principal.getName());
        String email = principal.getName();
        Booking booking = service.createBooking(email, dto);
        logger.info("Booking created successfully with ID: {}", booking.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created successfully", booking));
    }

    // ✅ Get all bookings
    @GetMapping
    public ResponseEntity<ApiResponse<List<Booking>>> getAll(Principal principal) {
        logger.info("GET /api/bookings — Fetching bookings");
        String email = principal != null ? principal.getName() : null;
        String role = null;
        if (principal instanceof org.springframework.security.core.Authentication auth) {
            role = auth.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .findFirst()
                    .orElse(null);
        } else if (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() != null) {
            var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            role = auth.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .findFirst()
                    .orElse(null);
        }
        List<Booking> bookings = service.getAllBookings(email, role);
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched successfully", bookings));
    }


    // ✅ Update booking (partial update supported)
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Booking>> updateBooking(@PathVariable Long id,
                                                               @RequestBody BookingRequestDTO dto) {
        logger.info("PUT /api/bookings/{} — Updating booking", id);
        Booking updated = service.updateBooking(id, dto);
        logger.info("Booking ID: {} updated successfully", id);
        return ResponseEntity.ok(ApiResponse.success("Booking updated successfully", updated));
    }

    // ✅ Delete booking by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteBooking(@PathVariable Long id) {
        logger.info("DELETE /api/bookings/{} — Deleting booking", id);
        service.deleteBooking(id);
        logger.info("Booking ID: {} deleted successfully", id);
        return ResponseEntity.ok(ApiResponse.success("Booking deleted successfully", "Booking with id " + id + " has been deleted"));
    }

    // ✅ Complete booking (triggers Record + Billing updates via REST)
    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<Booking>> completeBooking(@PathVariable Long id,
                                                               HttpServletRequest request) {
        logger.info("PUT /api/bookings/{}/complete — Completing booking", id);
        String jwtToken = request.getHeader("Authorization");
        Booking completed = service.completeBooking(id, jwtToken);
        logger.info("Booking ID: {} completed successfully", id);
        return ResponseEntity.ok(ApiResponse.success("Booking completed successfully", completed));
    }
}