package com.parkease.model;

import jakarta.persistence.*;

@Entity
@Table(name="vehicles")
public class Vehicle {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long vehicleId;
    @ManyToOne(optional=false) @JoinColumn(name="user_id") private User owner;
    @Column(nullable=false) private String registrationNumber;
    @Column(nullable=false) private String make;
    @Column(nullable=false) private String model;
    @Column(nullable=false) private String color;
    @Column(nullable=false) private String vehicleType;
    @Column(nullable=true) private Boolean parked=false;
    private Long slotId;
    private java.time.LocalDateTime parkedAt;
    @Column(nullable=true) private String loginPassword;

    public Long getVehicleId(){return vehicleId;} public void setVehicleId(Long vehicleId){this.vehicleId=vehicleId;}
    public User getOwner(){return owner;} public void setOwner(User owner){this.owner=owner;}
    public String getRegistrationNumber(){return registrationNumber;} public void setRegistrationNumber(String registrationNumber){this.registrationNumber=registrationNumber;}
    public String getMake(){return make;} public void setMake(String make){this.make=make;}
    public String getModel(){return model;} public void setModel(String model){this.model=model;}
    public String getColor(){return color;} public void setColor(String color){this.color=color;}
    public String getVehicleType(){return vehicleType;} public void setVehicleType(String vehicleType){this.vehicleType=vehicleType;}
    public boolean isParked(){return Boolean.TRUE.equals(parked);} public void setParked(boolean parked){this.parked=parked;}
    public Long getSlotId(){return slotId;} public void setSlotId(Long slotId){this.slotId=slotId;}
    public java.time.LocalDateTime getParkedAt(){return parkedAt;} public void setParkedAt(java.time.LocalDateTime parkedAt){this.parkedAt=parkedAt;}
    public String getLoginPassword(){return loginPassword;} public void setLoginPassword(String loginPassword){this.loginPassword=loginPassword;}
}
