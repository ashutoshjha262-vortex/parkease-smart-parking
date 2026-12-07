package com.parkease.dto;

import java.time.LocalDateTime;

public class Dtos {
    public record LoginRequest(String email, String password) {}
    public record RegisterRequest(String name, String email, String password) {}
    public record BookingRequest(Long slotId, LocalDateTime startTime, LocalDateTime endTime) {}
    public record LotRequest(String name, String address, String hours, Double rate) {}
    public record SlotRequest(Long lotId, String label, String status) {}
    public record VehicleRequest(String registrationNumber, String make, String model, String color, String vehicleType, String loginPassword, Long lotId, Long slotId, Boolean parked) {}
}
