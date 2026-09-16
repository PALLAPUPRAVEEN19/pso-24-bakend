package soa.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import soa.entity.ServiceRecord;

@Repository
public interface ServiceRecordRepository extends JpaRepository<ServiceRecord, Long> {
    List<ServiceRecord> findByVehicleId(Long vehicleId);
    List<ServiceRecord> findByBookingId(Long bookingId);
    List<ServiceRecord> findByBookingIdIn(List<Long> bookingIds);
    List<ServiceRecord> findByTechnicianId(Long technicianId);
    List<ServiceRecord> findByTechnicianName(String technicianName);
}
