package soa.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import soa.dto.ApiResponse;
import soa.entity.Invoice;
import soa.service.InvoiceService;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceController.class);

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @PostMapping("/generate/{serviceRecordId}")
    public ResponseEntity<ApiResponse<Invoice>> generateInvoice(@PathVariable Long serviceRecordId,
                                                                 HttpServletRequest request) {
        logger.info("POST /api/invoices/generate/{} — Generating invoice", serviceRecordId);
        String jwtToken = request.getHeader("Authorization");
        Invoice invoice = service.generateInvoice(serviceRecordId, jwtToken);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Invoice generated successfully", invoice));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Invoice>> getInvoiceById(@PathVariable Long id) {
        logger.info("GET /api/invoices/{} — Fetching invoice", id);
        Invoice invoice = service.getInvoiceById(id);
        return ResponseEntity.ok(ApiResponse.success("Invoice fetched successfully", invoice));
    }

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<ApiResponse<List<Invoice>>> getInvoicesByVehicleId(@PathVariable Long vehicleId) {
        logger.info("GET /api/invoices/vehicle/{} — Fetching invoices for vehicle", vehicleId);
        List<Invoice> invoices = service.getInvoicesByVehicleId(vehicleId);
        return ResponseEntity.ok(ApiResponse.success("Invoices fetched successfully", invoices));
    }
}
