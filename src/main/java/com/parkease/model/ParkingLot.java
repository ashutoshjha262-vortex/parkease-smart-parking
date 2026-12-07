package com.parkease.model;

import jakarta.persistence.*;

@Entity
@Table(name="parking_lots")
public class ParkingLot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long lotId;
    @Column(nullable=false) private String name;
    @Column(nullable=false) private String address;
    @Column(nullable=false) private String hours;
    @Column(nullable=false) private Double rate;

    public Long getLotId(){return lotId;} public void setLotId(Long lotId){this.lotId=lotId;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getAddress(){return address;} public void setAddress(String address){this.address=address;}
    public String getHours(){return hours;} public void setHours(String hours){this.hours=hours;}
    public Double getRate(){return rate;} public void setRate(Double rate){this.rate=rate;}
}
