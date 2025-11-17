package com.example.hotel.repository;

import com.example.hotel.entity.Booking;
import com.example.hotel.entity.BookingStatus;
import com.example.hotel.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Overlap rule: (existing.checkIn < newCheckOut) AND (existing.checkOut > newCheckIn)
    @Query("""
           SELECT b FROM Booking b
           WHERE b.room = :room
             AND b.status = com.example.hotel.entity.BookingStatus.CONFIRMED
             AND b.checkIn < :checkOut
             AND b.checkOut > :checkIn
           """)
    List<Booking> findOverlaps(Room room, LocalDate checkIn, LocalDate checkOut);

    List<Booking> findByRoomIdAndStatus(Long roomId, BookingStatus status);
}
