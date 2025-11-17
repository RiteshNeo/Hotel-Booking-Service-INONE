package com.example.hotel.dto;

import java.time.LocalDate;

public class BookingResponse {
    private Long bookingId;
    private Long roomId;
    private Long customerId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private String status;

    public BookingResponse(Long bookingId, Long roomId, Long customerId,
                           LocalDate checkIn, LocalDate checkOut, String status) {
        this.bookingId = bookingId;
        this.roomId = roomId;
        this.customerId = customerId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = status;
    }

    public Long getBookingId() { return bookingId; }
    public Long getRoomId() { return roomId; }
    public Long getCustomerId() { return customerId; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public String getStatus() { return status; }
}
