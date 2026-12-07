package com.parkease.repository;

import com.parkease.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle,Long> {
    List<Vehicle> findByOwnerUserIdOrderByVehicleIdDesc(Long userId);
}
