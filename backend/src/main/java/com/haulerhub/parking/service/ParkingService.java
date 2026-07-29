package com.haulerhub.parking.service;

import com.haulerhub.booking.service.BookingService;
import com.haulerhub.common.exception.InvalidBookingRequestException;
import com.haulerhub.common.exception.ResourceNotFoundException;
import com.haulerhub.parking.dto.AvailabilityCheckRequest;
import com.haulerhub.parking.dto.AvailabilityCheckResponse;
import com.haulerhub.parking.dto.ParkingLotResponse;
import com.haulerhub.parking.dto.ParkingSlotResponse;
import com.haulerhub.parking.entity.ParkingLot;
import com.haulerhub.parking.entity.ParkingSlot;
import com.haulerhub.parking.mapper.ParkingMapper;
import com.haulerhub.parking.repository.ParkingLotRepository;
import com.haulerhub.parking.repository.ParkingSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ParkingService {

    private final ParkingLotRepository parkingLotRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ParkingMapper parkingMapper;
    private final BookingService bookingService;

    public ParkingService(
            ParkingLotRepository parkingLotRepository,
            ParkingSlotRepository parkingSlotRepository,
            ParkingMapper parkingMapper,
            BookingService bookingService) {
        this.parkingLotRepository = parkingLotRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.parkingMapper = parkingMapper;
        this.bookingService = bookingService;
    }

    @Transactional(readOnly = true)
    public List<ParkingLotResponse> getAllLots() {
        return parkingLotRepository.findByActiveTrue().stream()
                .map(parkingMapper::toLotResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ParkingLotResponse getLotById(Long id) {
        ParkingLot lot = parkingLotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking lot not found: " + id));
        return parkingMapper.toLotResponse(lot);
    }

    @Transactional(readOnly = true)
    public List<ParkingSlotResponse> getSlots(Long parkingLotId) {
        List<ParkingSlot> slots = parkingLotId == null
                ? parkingSlotRepository.findByActiveTrue()
                : parkingSlotRepository.findByParkingLotIdAndActiveTrue(parkingLotId);
        return slots.stream().map(parkingMapper::toSlotResponse).toList();
    }

    @Transactional(readOnly = true)
    public ParkingSlotResponse getSlotById(Long id) {
        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found: " + id));
        return parkingMapper.toSlotResponse(slot);
    }

    @Transactional(readOnly = true)
    public AvailabilityCheckResponse checkAvailability(AvailabilityCheckRequest request) {
        if (!request.getExpectedDeparture().isAfter(request.getExpectedArrival())) {
            throw new InvalidBookingRequestException("Expected departure must be after expected arrival");
        }

        ParkingSlot slot = parkingSlotRepository.findById(request.getParkingSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parking slot not found: " + request.getParkingSlotId()));

        if (!Boolean.TRUE.equals(slot.getActive())) {
            throw new InvalidBookingRequestException("Parking slot is not active: " + slot.getSlotCode());
        }

        boolean available = bookingService.isSlotAvailable(
                slot.getId(), request.getExpectedArrival(), request.getExpectedDeparture());

        AvailabilityCheckResponse response = new AvailabilityCheckResponse();
        response.setParkingSlotId(slot.getId());
        response.setSlotCode(slot.getSlotCode());
        response.setExpectedArrival(request.getExpectedArrival());
        response.setExpectedDeparture(request.getExpectedDeparture());
        response.setAvailable(available);
        response.setEstimatedCharge(bookingService.estimateCharge(
                slot.getId(), request.getExpectedArrival(), request.getExpectedDeparture()));
        response.setMessage(available
                ? "Slot is available for the requested time range"
                : "Slot is not available for the requested time range");
        return response;
    }
}
