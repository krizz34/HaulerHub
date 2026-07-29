package com.haulerhub.parking.controller;

import com.haulerhub.parking.dto.AvailabilityCheckRequest;
import com.haulerhub.parking.dto.AvailabilityCheckResponse;
import com.haulerhub.parking.dto.ParkingLotResponse;
import com.haulerhub.parking.dto.ParkingSlotResponse;
import com.haulerhub.parking.service.ParkingService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/parking")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @GetMapping("/lots")
    public ResponseEntity<List<ParkingLotResponse>> getLots() {
        return ResponseEntity.ok(parkingService.getAllLots());
    }

    @GetMapping("/lots/{id}")
    public ResponseEntity<ParkingLotResponse> getLot(@PathVariable Long id) {
        return ResponseEntity.ok(parkingService.getLotById(id));
    }

    @GetMapping("/slots")
    public ResponseEntity<List<ParkingSlotResponse>> getSlots(
            @RequestParam(required = false) Long parkingLotId) {
        return ResponseEntity.ok(parkingService.getSlots(parkingLotId));
    }

    @GetMapping("/slots/{id}")
    public ResponseEntity<ParkingSlotResponse> getSlot(@PathVariable Long id) {
        return ResponseEntity.ok(parkingService.getSlotById(id));
    }

    @PostMapping("/availability")
    public ResponseEntity<AvailabilityCheckResponse> checkAvailability(
            @Valid @RequestBody AvailabilityCheckRequest request) {
        return ResponseEntity.ok(parkingService.checkAvailability(request));
    }
}
