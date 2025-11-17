package com.example.hotel.controller;

import com.example.hotel.entity.Hotel;
import com.example.hotel.entity.Room;
import com.example.hotel.exception.NotFoundException;
import com.example.hotel.repository.HotelRepository;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.service.AvailabilityService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomRepository roomRepo;
    private final HotelRepository hotelRepo;
    private final AvailabilityService availabilityService;

    public RoomController(RoomRepository roomRepo,
                          HotelRepository hotelRepo,
                          AvailabilityService availabilityService) {
        this.roomRepo = roomRepo;
        this.hotelRepo = hotelRepo;
        this.availabilityService = availabilityService;
    }

    @PostMapping("/hotel/{hotelId}")
    public Room create(@PathVariable Long hotelId, @RequestBody Room r) {
        Hotel h = hotelRepo.findById(hotelId)
                .orElseThrow(() -> new NotFoundException("Hotel not found: " + hotelId));
        r.setHotel(h);
        return roomRepo.save(r);
    }

    @GetMapping("/hotel/{hotelId}")
    public List<Room> listByHotel(@PathVariable Long hotelId) {
        return roomRepo.findByHotelId(hotelId);
    }

    @GetMapping("/available")
    public List<Room> available(
            @RequestParam Long hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        return availabilityService.findAvailableRooms(hotelId, checkIn, checkOut);
    }
}
