package com.example.hotel.service;

import com.example.hotel.entity.Room;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.exception.NotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {

    private final RoomRepository roomRepo;
    private final BookingRepository bookingRepo;

    public AvailabilityService(RoomRepository roomRepo, BookingRepository bookingRepo) {
        this.roomRepo = roomRepo;
        this.bookingRepo = bookingRepo;
    }

    public List<Room> findAvailableRooms(Long hotelId, LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Invalid dates: checkOut must be after checkIn");
        }
        List<Room> rooms = roomRepo.findByHotelId(hotelId);
        if (rooms.isEmpty()) {
            throw new NotFoundException("No rooms found for hotel id " + hotelId);
        }
        return rooms.stream()
                .filter(r -> bookingRepo.findOverlaps(r, checkIn, checkOut).isEmpty())
                .collect(Collectors.toList());
    }
}
