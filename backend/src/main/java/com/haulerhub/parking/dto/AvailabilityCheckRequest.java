package com.haulerhub.parking.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class AvailabilityCheckRequest {

    @NotNull(message = "parkingSlotId is required")
    private Long parkingSlotId;

    @NotNull(message = "expectedArrival is required")
    private LocalDateTime expectedArrival;

    @NotNull(message = "expectedDeparture is required")
    private LocalDateTime expectedDeparture;

    public Long getParkingSlotId() {
        return parkingSlotId;
    }

    public void setParkingSlotId(Long parkingSlotId) {
        this.parkingSlotId = parkingSlotId;
    }

    public LocalDateTime getExpectedArrival() {
        return expectedArrival;
    }

    public void setExpectedArrival(LocalDateTime expectedArrival) {
        this.expectedArrival = expectedArrival;
    }

    public LocalDateTime getExpectedDeparture() {
        return expectedDeparture;
    }

    public void setExpectedDeparture(LocalDateTime expectedDeparture) {
        this.expectedDeparture = expectedDeparture;
    }
}
