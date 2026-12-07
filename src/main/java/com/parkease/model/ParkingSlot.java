package com.parkease.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name="parking_slots")
public class ParkingSlot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long slotId;
    @ManyToOne(optional=false) @JoinColumn(name="lot_id") @JsonIgnoreProperties("hibernateLazyInitializer")
    private ParkingLot lot;
    @Column(nullable=false) private String label;
    @Column(nullable=false) private String status;

    public Long getSlotId(){return slotId;} public void setSlotId(Long slotId){this.slotId=slotId;}
    public ParkingLot getLot(){return lot;} public void setLot(ParkingLot lot){this.lot=lot;}
    public String getLabel(){return label;} public void setLabel(String label){this.label=label;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
