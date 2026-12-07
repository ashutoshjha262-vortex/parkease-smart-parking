package com.parkease.repository;
import com.parkease.model.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SlotRepository extends JpaRepository<ParkingSlot,Long>{ List<ParkingSlot> findByLotLotId(Long lotId); }
