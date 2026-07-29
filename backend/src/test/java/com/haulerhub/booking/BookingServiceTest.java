package com.haulerhub.booking;

import com.haulerhub.booking.dto.CreateBookingRequest;
import com.haulerhub.booking.dto.BookingResponse;
import com.haulerhub.booking.service.BookingService;
import com.haulerhub.common.constants.BookingStatus;
import com.haulerhub.common.exception.BookingConflictException;
import com.haulerhub.common.exception.InvalidBookingRequestException;
import com.haulerhub.common.exception.InvalidBookingStatusException;
import com.haulerhub.parking.entity.ParkingLot;
import com.haulerhub.parking.entity.ParkingSlot;
import com.haulerhub.parking.repository.ParkingLotRepository;
import com.haulerhub.parking.repository.ParkingSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ParkingLotRepository parkingLotRepository;

    @Autowired
    private ParkingSlotRepository parkingSlotRepository;

    private ParkingSlot slot;

    @BeforeEach
    void setUp() {
        ParkingLot lot = new ParkingLot();
        lot.setLotCode("TEST-LOT");
        lot.setName("Test Lot");
        lot.setAddress("Test Address");
        lot.setDescription("Test");
        lot.setHourlyRate(new BigDecimal("40.00"));
        lot.setTotalSlots(1);
        lot.setActive(true);
        lot = parkingLotRepository.save(lot);

        ParkingSlot parkingSlot = new ParkingSlot();
        parkingSlot.setSlotCode("TEST-SLOT");
        parkingSlot.setParkingLot(lot);
        parkingSlot.setSlotName("Test Bay");
        parkingSlot.setSlotType("HEAVY_VEHICLE");
        parkingSlot.setActive(true);
        slot = parkingSlotRepository.save(parkingSlot);
    }

    @Test
    void createsPendingBookingWithReferenceAndCharge() {
        CreateBookingRequest request = buildRequest(
                LocalDateTime.of(2026, 8, 1, 9, 0),
                LocalDateTime.of(2026, 8, 1, 11, 0));

        BookingResponse response = bookingService.createBooking(request);

        assertNotNull(response.getId());
        assertNotNull(response.getBookingReferenceNumber());
        assertTrue(response.getBookingReferenceNumber().startsWith("HH-"));
        assertEquals(BookingStatus.PENDING, response.getStatus());
        assertEquals(new BigDecimal("80.00"), response.getEstimatedCharge());
        assertEquals("Ramesh Kumar", response.getDriverName());
    }

    @Test
    void rejectsInvalidDateRangeOnCreate() {
        CreateBookingRequest request = buildRequest(
                LocalDateTime.of(2026, 8, 1, 12, 0),
                LocalDateTime.of(2026, 8, 1, 10, 0));

        assertThrows(InvalidBookingRequestException.class,
                () -> bookingService.createBooking(request));
    }

    @Test
    void detectsOverlappingReservation() {
        bookingService.createBooking(buildRequest(
                LocalDateTime.of(2026, 8, 1, 9, 0),
                LocalDateTime.of(2026, 8, 1, 12, 0)));

        CreateBookingRequest overlapping = buildRequest(
                LocalDateTime.of(2026, 8, 1, 11, 0),
                LocalDateTime.of(2026, 8, 1, 13, 0));

        assertThrows(BookingConflictException.class,
                () -> bookingService.createBooking(overlapping));
    }

    @Test
    void allowsAdjacentNonOverlappingBookings() {
        bookingService.createBooking(buildRequest(
                LocalDateTime.of(2026, 8, 1, 9, 0),
                LocalDateTime.of(2026, 8, 1, 12, 0)));

        BookingResponse adjacent = bookingService.createBooking(buildRequest(
                LocalDateTime.of(2026, 8, 1, 12, 0),
                LocalDateTime.of(2026, 8, 1, 14, 0)));

        assertEquals(BookingStatus.PENDING, adjacent.getStatus());
    }

    @Test
    void rejectedBookingDoesNotBlockAvailability() {
        BookingResponse first = bookingService.createBooking(buildRequest(
                LocalDateTime.of(2026, 8, 1, 9, 0),
                LocalDateTime.of(2026, 8, 1, 12, 0)));

        bookingService.reject(first.getId(), "Slot maintenance");

        BookingResponse second = bookingService.createBooking(buildRequest(
                LocalDateTime.of(2026, 8, 1, 10, 0),
                LocalDateTime.of(2026, 8, 1, 11, 0)));

        assertEquals(BookingStatus.PENDING, second.getStatus());
    }

    @Test
    void enforcesStatusTransitions() {
        BookingResponse booking = bookingService.createBooking(buildRequest(
                LocalDateTime.of(2026, 8, 2, 9, 0),
                LocalDateTime.of(2026, 8, 2, 11, 0)));

        BookingResponse approved = bookingService.approve(booking.getId(), null);
        assertEquals(BookingStatus.APPROVED, approved.getStatus());

        BookingResponse arrived = bookingService.markArrived(booking.getId(), null);
        assertEquals(BookingStatus.ARRIVED, arrived.getStatus());

        BookingResponse completed = bookingService.markCompleted(booking.getId(), null);
        assertEquals(BookingStatus.COMPLETED, completed.getStatus());

        assertThrows(InvalidBookingStatusException.class,
                () -> bookingService.approve(booking.getId(), null));
    }

    @Test
    void cannotArriveFromPending() {
        BookingResponse booking = bookingService.createBooking(buildRequest(
                LocalDateTime.of(2026, 8, 3, 9, 0),
                LocalDateTime.of(2026, 8, 3, 11, 0)));

        assertThrows(InvalidBookingStatusException.class,
                () -> bookingService.markArrived(booking.getId(), null));
    }

    private CreateBookingRequest buildRequest(LocalDateTime arrival, LocalDateTime departure) {
        CreateBookingRequest request = new CreateBookingRequest();
        request.setParkingSlotId(slot.getId());
        request.setDriverName("Ramesh Kumar");
        request.setPhoneNumber("9876543210");
        request.setVehicleNumber("DL01AB1234");
        request.setOriginLocation("Sonipat");
        request.setExpectedArrival(arrival);
        request.setExpectedDeparture(departure);
        return request;
    }
}
