package com.example.hotel.service;

import com.example.hotel.dto.BookingRequest;
import com.example.hotel.dto.BookingResponse;
import com.example.hotel.entity.*;
import com.example.hotel.exception.BadRequestException;
import com.example.hotel.exception.NotFoundException;
import com.example.hotel.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepo;
    private final RoomRepository roomRepo;
    private final CustomerRepository customerRepo;

    public BookingService(BookingRepository bookingRepo, RoomRepository roomRepo, CustomerRepository customerRepo) {
        this.bookingRepo = bookingRepo;
        this.roomRepo = roomRepo;
        this.customerRepo = customerRepo;
    }

    @Transactional
    public BookingResponse create(BookingRequest req) {
        if (!req.getCheckOut().isAfter(req.getCheckIn())) {
            throw new BadRequestException("checkOut must be after checkIn");
        }

        Room room = roomRepo.findById(req.getRoomId())
                .orElseThrow(() -> new NotFoundException("Room not found: " + req.getRoomId()));
        Customer customer = customerRepo.findById(req.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found: " + req.getCustomerId()));

        boolean hasOverlap = !bookingRepo.findOverlaps(room, req.getCheckIn(), req.getCheckOut()).isEmpty();
        if (hasOverlap) {
            throw new BadRequestException("Room is not available in the given date range");
        }

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setCustomer(customer);
        booking.setCheckIn(req.getCheckIn());
        booking.setCheckOut(req.getCheckOut());
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepo.save(booking);
        return new BookingResponse(saved.getId(), room.getId(), customer.getId(),
                saved.getCheckIn(), saved.getCheckOut(), saved.getStatus().name());
    }

    @Transactional
    public BookingResponse cancel(Long bookingId) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        if (b.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking already cancelled");
        }
        b.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepo.save(b);
        return new BookingResponse(saved.getId(), saved.getRoom().getId(), saved.getCustomer().getId(),
                saved.getCheckIn(), saved.getCheckOut(), saved.getStatus().name());
    }

    public List<Booking> all() {
        return bookingRepo.findAll();
    }
}
