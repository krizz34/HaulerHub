package com.haulerhub.booking.controller;

import com.haulerhub.booking.dto.BookingResponse;
import com.haulerhub.booking.dto.CreateBookingRequest;
import com.haulerhub.booking.dto.StatusUpdateRequest;
import com.haulerhub.booking.service.BookingService;
import com.haulerhub.common.constants.BookingStatus;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    @GetMapping("/reference/{bookingReferenceNumber}")
    public ResponseEntity<BookingResponse> getByReference(
            @PathVariable String bookingReferenceNumber) {
        return ResponseEntity.ok(bookingService.getByReference(bookingReferenceNumber));
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> listBookings(
            @RequestParam(required = false) BookingStatus status) {
        return ResponseEntity.ok(bookingService.listBookings(status));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<BookingResponse> approve(
            @PathVariable Long id,
            @RequestBody(required = false) StatusUpdateRequest request) {
        return ResponseEntity.ok(bookingService.approve(id, remarksOf(request)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<BookingResponse> reject(
            @PathVariable Long id,
            @RequestBody(required = false) StatusUpdateRequest request) {
        return ResponseEntity.ok(bookingService.reject(id, remarksOf(request)));
    }

    @PostMapping("/{id}/arrive")
    public ResponseEntity<BookingResponse> markArrived(
            @PathVariable Long id,
            @RequestBody(required = false) StatusUpdateRequest request) {
        return ResponseEntity.ok(bookingService.markArrived(id, remarksOf(request)));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<BookingResponse> markCompleted(
            @PathVariable Long id,
            @RequestBody(required = false) StatusUpdateRequest request) {
        return ResponseEntity.ok(bookingService.markCompleted(id, remarksOf(request)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancel(
            @PathVariable Long id,
            @RequestBody(required = false) StatusUpdateRequest request) {
        return ResponseEntity.ok(bookingService.cancel(id, remarksOf(request)));
    }

    private String remarksOf(StatusUpdateRequest request) {
        return request == null ? null : request.getRemarks();
    }
}
