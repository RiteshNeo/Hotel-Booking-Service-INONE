package com.example.hotel.controller;

import com.example.hotel.entity.Hotel;
import com.example.hotel.exception.NotFoundException;
import com.example.hotel.repository.HotelRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final HotelRepository hotelRepo;

    public HotelController(HotelRepository hotelRepo) {
        this.hotelRepo = hotelRepo;
    }

    @PostMapping
    public ResponseEntity<Hotel> create(@Valid @RequestBody Hotel h) {
        return ResponseEntity.ok(hotelRepo.save(h));
    }

    @GetMapping
    public List<Hotel> all() {
        return hotelRepo.findAll();
    }

    @GetMapping("/{id}")
    public Hotel one(@PathVariable Long id) {
        return hotelRepo.findById(id).orElseThrow(() -> new NotFoundException("Hotel not found: " + id));
    }

    @PutMapping("/{id}")
    public Hotel update(@PathVariable Long id, @RequestBody Hotel h) {
        Hotel existing = hotelRepo.findById(id).orElseThrow(() -> new NotFoundException("Hotel not found: " + id));
        existing.setName(h.getName());
        existing.setCity(h.getCity());
        existing.setAddress(h.getAddress());
        return hotelRepo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        hotelRepo.deleteById(id);
    }
}
