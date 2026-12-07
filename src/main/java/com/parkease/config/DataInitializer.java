package com.parkease.config;

import com.parkease.model.User;
import com.parkease.model.ParkingLot;
import com.parkease.model.ParkingSlot;
import com.parkease.model.Vehicle;
import com.parkease.repository.UserRepository;
import com.parkease.repository.LotRepository;
import com.parkease.repository.SlotRepository;
import com.parkease.repository.VehicleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean CommandLineRunner seed(UserRepository users, LotRepository lots, SlotRepository slots, VehicleRepository vehicles, PasswordEncoder encoder){
        return args -> {
            if(users.count()==0){
                User admin=new User(); admin.setName("Demo Admin"); admin.setEmail("ASHU1234"); admin.setPasswordHash(encoder.encode("12345678")); admin.setRole("ADMIN"); users.save(admin);
                User user=new User(); user.setName("Demo Driver"); user.setEmail("user@parkease.demo"); user.setPasswordHash(encoder.encode("user123")); user.setRole("USER"); users.save(user);
            }
            else {
                users.findAll().stream().filter(u->"ADMIN".equals(u.getRole())).forEach(admin->{admin.setEmail("ASHU1234");admin.setPasswordHash(encoder.encode("12345678"));users.save(admin);});
            }
            if(lots.count()==0){
                ParkingLot downtown=new ParkingLot(); downtown.setName("Central Plaza Garage"); downtown.setAddress("100 Market Street, Downtown"); downtown.setHours("06:00–23:00"); downtown.setRate(3.50); lots.save(downtown);
                ParkingLot station=new ParkingLot(); station.setName("Railway Square Parking"); station.setAddress("25 Station Road"); station.setHours("24 Hours"); station.setRate(2.75); lots.save(station);
                ParkingLot campus=new ParkingLot(); campus.setName("Green Campus Lot"); campus.setAddress("42 University Avenue"); campus.setHours("07:00–22:00"); campus.setRate(1.50); lots.save(campus);
                for(ParkingLot lot:lots.findAll()) for(int i=1;i<=6;i++){ ParkingSlot slot=new ParkingSlot(); slot.setLot(lot); slot.setLabel("Slot "+i); slot.setStatus(i==3&&lot.getLotId()%2==0?"Maintenance":"Available"); slots.save(slot); }
            }
            if(vehicles.count()==0){
                User demo=users.findByEmail("user@parkease.demo").orElse(null);
                if(demo!=null){Vehicle vehicle=new Vehicle();vehicle.setOwner(demo);vehicle.setRegistrationNumber("MH12AB1234");vehicle.setMake("Toyota");vehicle.setModel("Corolla");vehicle.setColor("Silver");vehicle.setVehicleType("Car");vehicle.setLoginPassword("1234");vehicle.setParked(false);vehicles.save(vehicle);}
            }
            for(Vehicle existing:vehicles.findAll()){
                existing.setRegistrationNumber(existing.getRegistrationNumber()==null?"":existing.getRegistrationNumber().trim().toUpperCase());
                if(existing.getLoginPassword()==null||existing.getLoginPassword().isBlank()) existing.setLoginPassword("1234");
                vehicles.save(existing);
            }
        };
    }
}
