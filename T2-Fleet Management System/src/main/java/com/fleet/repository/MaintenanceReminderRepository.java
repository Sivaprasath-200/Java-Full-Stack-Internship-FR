package com.fleet.repository;

import com.fleet.model.MaintenanceReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MaintenanceReminderRepository extends JpaRepository<MaintenanceReminder, Long> {
    List<MaintenanceReminder> findByVehicleId(Long vehicleId);
    List<MaintenanceReminder> findByIsSentFalseOrderByReminderDateAsc();
}
