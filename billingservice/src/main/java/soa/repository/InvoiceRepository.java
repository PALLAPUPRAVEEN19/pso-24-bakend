package soa.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import soa.entity.Invoice;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByVehicleId(Long vehicleId);
    List<Invoice> findByServiceRecordId(Long serviceRecordId);
    List<Invoice> findByBookingId(Long bookingId);
}
