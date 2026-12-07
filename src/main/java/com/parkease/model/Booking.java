package com.parkease.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="bookings")
public class Booking {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long bookingId;
    @ManyToOne(optional=false) @JoinColumn(name="user_id") private User user;
    @ManyToOne(optional=false) @JoinColumn(name="slot_id") private ParkingSlot slot;
    @Column(nullable=false) private LocalDateTime startTime;
    @Column(nullable=false) private LocalDateTime endTime;
    @Column(nullable=false) private String status;

    public Long getBookingId(){return bookingId;} public void setBookingId(Long bookingId){this.bookingId=bookingId;}
    public User getUser(){return user;} public void setUser(User user){this.user=user;}
    public ParkingSlot getSlot(){return slot;} public void setSlot(ParkingSlot slot){this.slot=slot;}
    public LocalDateTime getStartTime(){return startTime;} public void setStartTime(LocalDateTime startTime){this.startTime=startTime;}
    public LocalDateTime getEndTime(){return endTime;} public void setEndTime(LocalDateTime endTime){this.endTime=endTime;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
