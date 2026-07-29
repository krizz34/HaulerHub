package com.haulerhub.booking.service;

import com.haulerhub.booking.dto.BookingResponse;
import com.haulerhub.booking.dto.CreateBookingRequest;
import com.haulerhub.booking.entity.BookingRequest;
import com.haulerhub.booking.mapper.BookingMapper;
import com.haulerhub.booking.repository.BookingRequestRepository;
import com.haulerhub.common.constants.BookingStatus;
import com.haulerhub.common.exception.BookingConflictException;
import com.haulerhub.common.exception.InvalidBookingRequestException;
import com.haulerhub.common.exception.InvalidBookingStatusException;
import com.haulerhub.common.exception.ResourceNotFoundException;
import com.haulerhub.common.util.BookingReferenceGenerator;
import com.haulerhub.parking.entity.ParkingSlot;
import com.haulerhub.parking.repository.ParkingSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class BookingService {

    /**
     * Statuses that still reserve the slot and block overlapping bookings.
     * REJECTED, COMPLETED, and CANCELLED do not block availability.
     */
    private static final List<BookingStatus> BLOCKING_STATUSES = List.of(
            BookingStatus.PENDING,
            BookingStatus.APPROVED,
            BookingStatus.ARRIVED
    );

    private static final Map<BookingStatus, Set<BookingStatus>> ALLOWED_TRANSITIONS = Map.of(
            BookingStatus.PENDING, EnumSet.of(
                    BookingStatus.APPROVED, BookingStatus.REJECTED, BookingStatus.CANCELLED),
            BookingStatus.APPROVED, EnumSet.of(
                    BookingStatus.ARRIVED, BookingStatus.CANCELLED),
            BookingStatus.ARRIVED, EnumSet.of(
                    BookingStatus.COMPLETED)
    );

    private final BookingRequestRepository bookingRequestRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ChargeCalculator chargeCalculator;
    private final BookingMapper bookingMapper;

    public BookingService(
            BookingRequestRepository bookingRequestRepository,
            ParkingSlotRepository parkingSlotRepository,
            ChargeCalculator chargeCalculator,
            BookingMapper bookingMapper) {
        this.bookingRequestRepository = bookingRequestRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.chargeCalculator = chargeCalculator;
        this.bookingMapper = bookingMapper;
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        validateTimeRange(request.getExpectedArrival(), request.getExpectedDeparture());

        ParkingSlot slot = parkingSlotRepository.findById(request.getParkingSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parking slot not found: " + request.getParkingSlotId()));

        if (!Boolean.TRUE.equals(slot.getActive())) {
            throw new InvalidBookingRequestException("Parking slot is not active: " + slot.getSlotCode());
        }

        assertNoOverlap(slot.getId(), request.getExpectedArrival(), request.getExpectedDeparture());

        BigDecimal estimatedCharge = chargeCalculator.calculate(
                request.getExpectedArrival(),
                request.getExpectedDeparture(),
                slot.getParkingLot().getHourlyRate());

        BookingRequest booking = new BookingRequest();
        booking.setBookingReferenceNumber(generateUniqueReference());
        booking.setParkingSlot(slot);
        booking.setDriverName(request.getDriverName().trim());
        booking.setPhoneNumber(request.getPhoneNumber().trim());
        booking.setVehicleNumber(request.getVehicleNumber().trim());
        booking.setOriginLocation(request.getOriginLocation() != null
                ? request.getOriginLocation().trim() : null);
        booking.setExpectedArrival(request.getExpectedArrival());
        booking.setExpectedDeparture(request.getExpectedDeparture());
        booking.setEstimatedCharge(estimatedCharge);
        booking.setStatus(BookingStatus.PENDING);
        booking.setRemarks(request.getRemarks());

        BookingRequest saved = bookingRequestRepository.save(booking);
        return bookingMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public BookingResponse getByReference(String bookingReferenceNumber) {
        return bookingMapper.toResponse(findByReference(bookingReferenceNumber));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> listBookings(BookingStatus status) {
        List<BookingRequest> bookings = status == null
                ? bookingRequestRepository.findAllByOrderByCreatedDateDesc()
                : bookingRequestRepository.findByStatusOrderByCreatedDateDesc(status);
        return bookings.stream().map(bookingMapper::toResponse).toList();
    }

    @Transactional
    public BookingResponse approve(Long id, String remarks) {
        return transition(id, BookingStatus.APPROVED, remarks);
    }

    @Transactional
    public BookingResponse reject(Long id, String remarks) {
        return transition(id, BookingStatus.REJECTED, remarks);
    }

    @Transactional
    public BookingResponse markArrived(Long id, String remarks) {
        return transition(id, BookingStatus.ARRIVED, remarks);
    }

    @Transactional
    public BookingResponse markCompleted(Long id, String remarks) {
        return transition(id, BookingStatus.COMPLETED, remarks);
    }

    @Transactional
    public BookingResponse cancel(Long id, String remarks) {
        return transition(id, BookingStatus.CANCELLED, remarks);
    }

    /**
     * Returns true when the slot has no overlapping active reservation for the interval.
     * Overlap: existingArrival &lt; requestedDeparture AND existingDeparture &gt; requestedArrival.
     * Adjacent bookings (one ends exactly when another starts) are allowed.
     */
    @Transactional(readOnly = true)
    public boolean isSlotAvailable(Long slotId, LocalDateTime arrival, LocalDateTime departure) {
        validateTimeRange(arrival, departure);
        return bookingRequestRepository
                .findOverlappingBookings(slotId, arrival, departure, BLOCKING_STATUSES)
                .isEmpty();
    }

    public BigDecimal estimateCharge(Long slotId, LocalDateTime arrival, LocalDateTime departure) {
        ParkingSlot slot = parkingSlotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found: " + slotId));
        return chargeCalculator.calculate(arrival, departure, slot.getParkingLot().getHourlyRate());
    }

    private BookingResponse transition(Long id, BookingStatus target, String remarks) {
        BookingRequest booking = bookingRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));

        BookingStatus current = booking.getStatus();
        Set<BookingStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(target)) {
            throw new InvalidBookingStatusException(
                    "Cannot transition booking from " + current + " to " + target);
        }

        booking.setStatus(target);
        if (remarks != null && !remarks.isBlank()) {
            booking.setRemarks(remarks.trim());
        }

        return bookingMapper.toResponse(bookingRequestRepository.save(booking));
    }

    private void assertNoOverlap(Long slotId, LocalDateTime arrival, LocalDateTime departure) {
        List<BookingRequest> overlaps = bookingRequestRepository
                .findOverlappingBookings(slotId, arrival, departure, BLOCKING_STATUSES);
        if (!overlaps.isEmpty()) {
            throw new BookingConflictException(
                    "Requested time range conflicts with an existing reservation on this slot");
        }
    }

    private void validateTimeRange(LocalDateTime arrival, LocalDateTime departure) {
        if (arrival == null || departure == null) {
            throw new InvalidBookingRequestException("Arrival and departure times are required");
        }
        if (!departure.isAfter(arrival)) {
            throw new InvalidBookingRequestException("Expected departure must be after expected arrival");
        }
    }

    private BookingRequest findByReference(String bookingReferenceNumber) {
        return bookingRequestRepository.findByBookingReferenceNumber(bookingReferenceNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found for reference: " + bookingReferenceNumber));
    }

    private String generateUniqueReference() {
        String reference;
        do {
            reference = BookingReferenceGenerator.generate();
        } while (bookingRequestRepository.existsByBookingReferenceNumber(reference));
        return reference;
    }
}
