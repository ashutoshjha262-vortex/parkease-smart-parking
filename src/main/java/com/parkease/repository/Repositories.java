package com.parkease.repository;

import com.parkease.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.*;

public interface Repositories {
    interface UserRepository extends JpaRepository<User,Long>{ Optional<User> findByEmail(String email); }
    interface LotRepository extends JpaRepository<ParkingLot,Long>{}
    interface SlotRepository extends JpaRepository<ParkingSlot,Long>{ List<ParkingSlot> findByLotLotId(Long lotId); }
    interface BookingRepository extends JpaRepository<Booking,Long>{
        List<Booking> findByUserUserIdOrderByStartTimeDesc(Long userId);
        @Query("select b from Booking b where b.slot.slotId=:slotId and b.status='Confirmed' and b.startTime < :end and b.endTime > :start")
        List<Booking> findOverlaps(@Param("slotId") Long slotId,@Param("start") LocalDateTime start,@Param("end") LocalDateTime end);
    }
}
