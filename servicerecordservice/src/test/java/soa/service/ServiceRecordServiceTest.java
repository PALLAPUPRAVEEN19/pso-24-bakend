package soa.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import soa.client.BillingClient;
import soa.dto.ServiceRecordDTO;
import soa.entity.ServiceRecord;
import soa.exception.BadRequestException;
import soa.exception.ResourceNotFoundException;
import soa.repository.ServiceRecordRepository;

@ExtendWith(MockitoExtension.class)
public class ServiceRecordServiceTest {

    @Mock
    private ServiceRecordRepository repository;

    @Mock
    private BillingClient billingClient;

    @InjectMocks
    private ServiceRecordService serviceRecordService;

    private ServiceRecord record;

    @BeforeEach
    void setUp() {
        record = new ServiceRecord();
        record.setRecordId(10L);
        record.setVehicleId(101L);
        record.setBookingId(1L);
        record.setWorkPerformed("Oil Change");
        record.setPartsUsed("Filter & Oil");
        record.setStatus("COMPLETED");
        record.setServiceDate(LocalDate.now());
    }

    @Test
    void testCreateRecord_Success() {
        ServiceRecordDTO dto = new ServiceRecordDTO();
        dto.setVehicleId(101L);
        dto.setBookingId(1L);
        dto.setWorkPerformed("Oil Change");

        when(repository.save(any(ServiceRecord.class))).thenReturn(record);
        when(billingClient.generateInvoice(eq(10L), eq("jwt-token"))).thenReturn(Map.of("invoiceId", 50L));

        ServiceRecord created = serviceRecordService.createRecord(dto, "jwt-token");

        assertNotNull(created);
        assertEquals(10L, created.getRecordId());
        verify(billingClient, times(1)).generateInvoice(eq(10L), eq("jwt-token"));
    }

    @Test
    void testCreateRecord_DownstreamBillingFailure_ThrowsBadRequest() {
        ServiceRecordDTO dto = new ServiceRecordDTO();
        dto.setVehicleId(101L);
        dto.setBookingId(1L);

        when(repository.save(any(ServiceRecord.class))).thenReturn(record);
        doThrow(new RuntimeException("Billing service offline"))
                .when(billingClient).generateInvoice(eq(10L), eq("jwt-token"));

        assertThrows(BadRequestException.class, () -> {
            serviceRecordService.createRecord(dto, "jwt-token");
        });
    }

    @Test
    void testGetRecordById_Success() {
        when(repository.findById(10L)).thenReturn(Optional.of(record));

        ServiceRecord found = serviceRecordService.getRecordById(10L);

        assertNotNull(found);
        assertEquals(101L, found.getVehicleId());
    }

    @Test
    void testGetRecordById_NotFound_ThrowsException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            serviceRecordService.getRecordById(99L);
        });
    }

    @Test
    void testGetRecordsByVehicleId() {
        when(repository.findByVehicleId(101L)).thenReturn(List.of(record));

        List<ServiceRecord> records = serviceRecordService.getRecordsByVehicleId(101L);

        assertEquals(1, records.size());
    }
}
