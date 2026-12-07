package com.parkease.controller;

import com.parkease.dto.Dtos.*;
import com.parkease.model.*;
import com.parkease.repository.*;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final UserRepository users; private final LotRepository lots; private final SlotRepository slots; private final BookingRepository bookings; private final VehicleRepository vehicles; private final PasswordEncoder encoder;
    public ApiController(UserRepository users,LotRepository lots,SlotRepository slots,BookingRepository bookings,VehicleRepository vehicles,PasswordEncoder encoder){this.users=users;this.lots=lots;this.slots=slots;this.bookings=bookings;this.vehicles=vehicles;this.encoder=encoder;}

    @PostMapping("/auth/register") public ResponseEntity<?> register(@RequestBody RegisterRequest r){
        if(users.findByEmail(r.email().toLowerCase()).isPresent()) return ResponseEntity.badRequest().body(Map.of("message","Email is already registered"));
        if(r.name()==null||r.name().isBlank()||r.password()==null||r.password().length()<6) return ResponseEntity.badRequest().body(Map.of("message","Name required; password must be at least 6 characters"));
        User u=new User(); u.setName(r.name().trim()); u.setEmail(r.email().trim().toLowerCase()); u.setPasswordHash(encoder.encode(r.password())); u.setRole("USER"); users.save(u);
        u.setPasswordHash(null); return ResponseEntity.ok(u);
    }
    @PostMapping("/auth/login") public ResponseEntity<?> login(@RequestBody LoginRequest r){
        Optional<User> found=users.findAll().stream().filter(u->u.getEmail().equalsIgnoreCase(r.email().trim())&&encoder.matches(r.password(),u.getPasswordHash())).findFirst();
        if(found.isEmpty()) return ResponseEntity.status(401).body(Map.of("message","Invalid email or password"));
        User u=found.get(); u.setPasswordHash(null); return ResponseEntity.ok(u);
    }

    @GetMapping("/lots") public List<ParkingLot> lots(){return lots.findAll();}
    @PostMapping("/lots") public ResponseEntity<?> addLot(@RequestBody LotRequest r,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(!isAdmin(uid)) return ResponseEntity.status(403).body(Map.of("message","Admin access required"));
        ParkingLot lot=new ParkingLot(); lot.setName(r.name());lot.setAddress(r.address());lot.setHours(r.hours());lot.setRate(r.rate());return ResponseEntity.ok(lots.save(lot));
    }
    @PutMapping("/lots/{id}") public ResponseEntity<?> updateLot(@PathVariable Long id,@RequestBody LotRequest r,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(!isAdmin(uid)) return ResponseEntity.status(403).body(Map.of("message","Admin access required"));
        return lots.findById(id).map(l->{l.setName(r.name());l.setAddress(r.address());l.setHours(r.hours());l.setRate(r.rate());return ResponseEntity.ok(lots.save(l));}).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/slots") public List<ParkingSlot> allSlots(){return slots.findAll();}
    @GetMapping("/lots/{lotId}/slots") public List<ParkingSlot> lotSlots(@PathVariable Long lotId){return slots.findByLotLotId(lotId);}
    @PostMapping("/slots") public ResponseEntity<?> addSlot(@RequestBody SlotRequest r,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(!isAdmin(uid)) return ResponseEntity.status(403).body(Map.of("message","Admin access required"));
        return lots.findById(r.lotId()).map(l->{ParkingSlot s=new ParkingSlot();s.setLot(l);s.setLabel(r.label());s.setStatus(r.status());return ResponseEntity.ok(slots.save(s));}).orElse(ResponseEntity.badRequest().build());
    }
    @PutMapping("/slots/{id}") public ResponseEntity<?> updateSlot(@PathVariable Long id,@RequestBody Map<String,String> body,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(!isAdmin(uid)) return ResponseEntity.status(403).body(Map.of("message","Admin access required"));
        return slots.findById(id).map(s->{if(body.containsKey("label"))s.setLabel(body.get("label"));if(body.containsKey("status"))s.setStatus(body.get("status"));return ResponseEntity.ok(slots.save(s));}).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/bookings") public ResponseEntity<?> allBookings(@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(uid==null)return ResponseEntity.status(401).build(); if(isAdmin(uid))return ResponseEntity.ok(bookings.findAll());
        return ResponseEntity.ok(bookings.findByUserUserIdOrderByStartTimeDesc(uid));
    }
    @PostMapping("/bookings") public ResponseEntity<?> createBooking(@RequestBody BookingRequest r,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(uid==null)return ResponseEntity.status(401).body(Map.of("message","Login required"));
        Optional<User> u=users.findById(uid); Optional<ParkingSlot> s=slots.findById(r.slotId());
        if(u.isEmpty()||s.isEmpty())return ResponseEntity.badRequest().body(Map.of("message","Invalid user or slot"));
        if(!"Available".equalsIgnoreCase(s.get().getStatus()))return ResponseEntity.badRequest().body(Map.of("message","This slot is not available"));
        if(r.startTime()==null||r.endTime()==null||!r.endTime().isAfter(r.startTime())||r.startTime().isBefore(LocalDateTime.now()))return ResponseEntity.badRequest().body(Map.of("message","Choose a valid future time window"));
        if(!bookings.findOverlaps(r.slotId(),r.startTime(),r.endTime()).isEmpty())return ResponseEntity.badRequest().body(Map.of("message","The slot is already booked during this time"));
        Booking b=new Booking();b.setUser(u.get());b.setSlot(s.get());b.setStartTime(r.startTime());b.setEndTime(r.endTime());b.setStatus("Confirmed");return ResponseEntity.ok(bookings.save(b));
    }
    @PutMapping("/bookings/{id}/cancel") public ResponseEntity<?> cancel(@PathVariable Long id,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(uid==null)return ResponseEntity.status(401).build();
        return bookings.findById(id).map(b->{if(!isAdmin(uid)&&!b.getUser().getUserId().equals(uid))return ResponseEntity.status(403).body(Map.of("message","You cannot cancel another user's booking"));b.setStatus("Cancelled");return ResponseEntity.ok(bookings.save(b));}).orElse(ResponseEntity.notFound().build());
    }
    @PutMapping("/bookings/{id}/status") public ResponseEntity<?> status(@PathVariable Long id,@RequestBody Map<String,String> body,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(!isAdmin(uid))return ResponseEntity.status(403).body(Map.of("message","Admin access required"));
        return bookings.findById(id).map(b->{b.setStatus(body.getOrDefault("status","Confirmed"));return ResponseEntity.ok(bookings.save(b));}).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/vehicles") public ResponseEntity<?> vehicles(@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(uid==null)return ResponseEntity.status(401).build();
        if(isAdmin(uid))return ResponseEntity.ok(vehicles.findAll());
        return ResponseEntity.ok(vehicles.findByOwnerUserIdOrderByVehicleIdDesc(uid));
    }
    @PostMapping("/vehicles") public ResponseEntity<?> addVehicle(@RequestBody VehicleRequest r,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(uid==null)return ResponseEntity.status(401).body(Map.of("message","Login required"));
        Optional<User> owner=users.findById(uid); if(owner.isEmpty())return ResponseEntity.status(401).build();
        if(r.registrationNumber()==null||r.registrationNumber().isBlank()||r.make()==null||r.make().isBlank()||r.model()==null||r.model().isBlank())return ResponseEntity.badRequest().body(Map.of("message","Registration number, make, and model are required"));
        Vehicle v=new Vehicle(); v.setOwner(owner.get()); v.setRegistrationNumber(r.registrationNumber().trim().toUpperCase()); v.setMake(r.make().trim()); v.setModel(r.model().trim()); v.setColor(r.color()==null?"Not specified":r.color().trim()); v.setVehicleType(r.vehicleType()==null?"Car":r.vehicleType().trim()); v.setLoginPassword(r.loginPassword()==null||r.loginPassword().isBlank()?"1234":r.loginPassword().trim()); v.setParked(false);
        if(Boolean.TRUE.equals(r.parked())){
            if(r.slotId()==null)return ResponseEntity.badRequest().body(Map.of("message","Select a parking lot and slot"));
            Optional<ParkingSlot> selected=slots.findById(r.slotId()); if(selected.isEmpty())return ResponseEntity.badRequest().body(Map.of("message","Invalid parking slot"));
            ParkingSlot selectedSlot=selected.get(); if(!"Available".equalsIgnoreCase(selectedSlot.getStatus()))return ResponseEntity.badRequest().body(Map.of("message","Selected slot is not available"));
            v.setParked(true); v.setSlotId(r.slotId()); v.setParkedAt(java.time.LocalDateTime.now()); selectedSlot.setStatus("Booked"); slots.save(selectedSlot);
        }
        return ResponseEntity.ok(vehicles.save(v));
    }
    @PutMapping("/vehicles/{id}") public ResponseEntity<?> updateVehicle(@PathVariable Long id,@RequestBody VehicleRequest r,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(uid==null)return ResponseEntity.status(401).build();
        return vehicles.findById(id).map(v->{if(!isAdmin(uid)&&!v.getOwner().getUserId().equals(uid))return ResponseEntity.status(403).body(Map.of("message","You cannot edit another user's vehicle"));v.setRegistrationNumber(r.registrationNumber().trim().toUpperCase());v.setMake(r.make().trim());v.setModel(r.model().trim());v.setColor(r.color()==null?"Not specified":r.color().trim());v.setVehicleType(r.vehicleType()==null?"Car":r.vehicleType().trim());if(r.loginPassword()!=null&&!r.loginPassword().isBlank())v.setLoginPassword(r.loginPassword().trim());boolean parked=Boolean.TRUE.equals(r.parked());if(!parked){if(v.getSlotId()!=null){slots.findById(v.getSlotId()).ifPresent(old->{old.setStatus("Available");slots.save(old);});}v.setParked(false);v.setSlotId(null);v.setParkedAt(null);return ResponseEntity.ok(vehicles.save(v));}if(r.slotId()==null)return ResponseEntity.badRequest().body(Map.of("message","Select a parking lot and slot"));Optional<ParkingSlot> selected=slots.findById(r.slotId());if(selected.isEmpty())return ResponseEntity.badRequest().body(Map.of("message","Invalid parking slot"));ParkingSlot selectedSlot=selected.get();if(!v.isParked()&&!"Available".equalsIgnoreCase(selectedSlot.getStatus()))return ResponseEntity.badRequest().body(Map.of("message","Selected slot is not available"));if(v.getSlotId()!=null&&!v.getSlotId().equals(r.slotId()))slots.findById(v.getSlotId()).ifPresent(old->{old.setStatus("Available");slots.save(old);});v.setParked(true);v.setSlotId(r.slotId());if(v.getParkedAt()==null)v.setParkedAt(java.time.LocalDateTime.now());selectedSlot.setStatus("Booked");slots.save(selectedSlot);return ResponseEntity.ok(vehicles.save(v));}).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/vehicles/{id}") public ResponseEntity<?> deleteVehicle(@PathVariable Long id,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(uid==null)return ResponseEntity.status(401).build();
        return vehicles.findById(id).map(v->{if(!isAdmin(uid)&&!v.getOwner().getUserId().equals(uid))return ResponseEntity.status(403).body(Map.of("message","You cannot delete another user's vehicle"));if(v.getSlotId()!=null){slots.findById(v.getSlotId()).ifPresent(s->{s.setStatus("Available");slots.save(s);});}vehicles.delete(v);return ResponseEntity.ok(Map.of("message","Vehicle deleted"));}).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/public/info") public ResponseEntity<?> publicInfo(){
        Map<String,Object> result=new LinkedHashMap<>(); result.put("lots",lots.findAll());
        List<Map<String,Object>> slotData=new ArrayList<>(); for(ParkingSlot s:slots.findAll()){Map<String,Object> row=new LinkedHashMap<>();row.put("slotId",s.getSlotId());row.put("lotName",s.getLot().getName());row.put("label",s.getLabel());row.put("status",s.getStatus());slotData.add(row);}result.put("slots",slotData);return ResponseEntity.ok(result);
    }
    @PostMapping("/auth/vehicle") public ResponseEntity<?> vehicleLogin(@RequestBody Map<String,String> r){
        String registration=r.getOrDefault("registrationNumber","").trim().toUpperCase();String password=r.getOrDefault("password","").trim();
        Optional<Vehicle> found=vehicles.findAll().stream().filter(v->v.getRegistrationNumber().equalsIgnoreCase(registration)&&password.equals(v.getLoginPassword())).findFirst();
        if(found.isEmpty())return ResponseEntity.status(401).body(Map.of("message","Invalid vehicle number or password"));
        Vehicle v=found.get();Map<String,Object> result=new LinkedHashMap<>();result.put("vehicleId",v.getVehicleId());result.put("registrationNumber",v.getRegistrationNumber());result.put("make",v.getMake());result.put("model",v.getModel());result.put("role","VEHICLE");return ResponseEntity.ok(result);
    }
    @GetMapping("/vehicle/session") public ResponseEntity<?> vehicleSession(@RequestHeader(value="X-Vehicle-Id",required=false) Long vid){
        if(vid==null)return ResponseEntity.status(401).build();Optional<Vehicle> found=vehicles.findById(vid);if(found.isEmpty())return ResponseEntity.status(401).build();Vehicle v=found.get();ParkingLot lot=null;ParkingSlot slot=null;if(v.getSlotId()!=null){slot=slots.findById(v.getSlotId()).orElse(null);if(slot!=null)lot=slot.getLot();}
        double hourly=lot==null?0:lot.getRate();long elapsedSeconds=v.getParkedAt()==null?0:Math.max(0,java.time.Duration.between(v.getParkedAt(),java.time.LocalDateTime.now()).getSeconds());double fare=elapsedSeconds==0?0:Math.ceil(elapsedSeconds/3600.0)*hourly;
        Map<String,Object> result=new LinkedHashMap<>();result.put("vehicleId",v.getVehicleId());result.put("registrationNumber",v.getRegistrationNumber());result.put("parked",v.isParked());result.put("lotName",lot==null?"Not parked":lot.getName());result.put("slotLabel",slot==null?"—":slot.getLabel());result.put("parkedAt",v.getParkedAt());result.put("elapsedSeconds",elapsedSeconds);result.put("hourlyRate",hourly);result.put("fare",fare);return ResponseEntity.ok(result);
    }
    @PostMapping("/vehicles/{id}/park") public ResponseEntity<?> parkVehicle(@PathVariable Long id,@RequestBody Map<String,Object> r,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(!isAdmin(uid))return ResponseEntity.status(403).body(Map.of("message","Admin access required"));if(!r.containsKey("slotId"))return ResponseEntity.badRequest().body(Map.of("message","Slot is required"));Long slotId=Long.valueOf(r.get("slotId").toString());Optional<ParkingSlot> found=slots.findById(slotId);if(found.isEmpty())return ResponseEntity.badRequest().body(Map.of("message","Invalid slot"));ParkingSlot slot=found.get();if(!"Available".equalsIgnoreCase(slot.getStatus()))return ResponseEntity.badRequest().body(Map.of("message","Slot is not available"));
        return vehicles.findById(id).map(v->{v.setParked(true);v.setSlotId(slotId);v.setParkedAt(java.time.LocalDateTime.now());vehicles.save(v);slot.setStatus("Booked");slots.save(slot);return ResponseEntity.ok(Map.of("message","Vehicle parked","slotLabel",slot.getLabel()));}).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/vehicles/{id}/exit") public ResponseEntity<?> exitVehicle(@PathVariable Long id,@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(!isAdmin(uid))return ResponseEntity.status(403).body(Map.of("message","Admin access required"));return vehicles.findById(id).map(v->{Long slotId=v.getSlotId();if(slotId!=null){slots.findById(slotId).ifPresent(s->{s.setStatus("Available");slots.save(s);});}v.setParked(false);v.setSlotId(null);v.setParkedAt(null);vehicles.save(v);return ResponseEntity.ok(Map.of("message","Vehicle exited"));}).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/admin/vehicles") public ResponseEntity<?> adminVehicles(@RequestHeader(value="X-User-Id",required=false) Long uid){
        if(!isAdmin(uid))return ResponseEntity.status(403).body(Map.of("message","Admin access required"));List<Map<String,Object>> result=new ArrayList<>();for(Vehicle v:vehicles.findAll()){ParkingSlot slot=v.getSlotId()==null?null:slots.findById(v.getSlotId()).orElse(null);long seconds=v.getParkedAt()==null?0:Math.max(0,java.time.Duration.between(v.getParkedAt(),java.time.LocalDateTime.now()).getSeconds());double rate=slot==null?0:slot.getLot().getRate();double fare=seconds==0?0:Math.ceil(seconds/3600.0)*rate;Map<String,Object> row=new LinkedHashMap<>();row.put("vehicleId",v.getVehicleId());row.put("registrationNumber",v.getRegistrationNumber());row.put("make",v.getMake());row.put("model",v.getModel());row.put("color",v.getColor());row.put("vehicleType",v.getVehicleType());row.put("loginPassword",v.getLoginPassword());row.put("parked",v.isParked());row.put("slotLabel",slot==null?"—":slot.getLabel());row.put("lotName",slot==null?"—":slot.getLot().getName());row.put("parkedAt",v.getParkedAt());row.put("elapsedSeconds",seconds);row.put("hourlyRate",rate);row.put("fare",fare);result.add(row);}return ResponseEntity.ok(result);
    }
    private boolean isAdmin(Long uid){return uid!=null&&users.findById(uid).map(u->"ADMIN".equals(u.getRole())).orElse(false);} 
}
