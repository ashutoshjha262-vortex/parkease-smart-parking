package com.parkease.repository;
import com.parkease.model.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LotRepository extends JpaRepository<ParkingLot,Long>{}
