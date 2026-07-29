package com.haulerhub.parking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AvailabilityCheckResponse {

    private Long parkingSlotId;
    private String slotCode;
    private LocalDateTime expectedArrival;
    private LocalDateTime expectedDeparture;
    private boolean available;
    private BigDecimal estimatedCharge;
    private String message;

    public Long getParkingSlotId() {
        return parkingSlotId;
    }

    public void setParkingSlotId(Long parkingSlotId) {
        this.parkingSlotId = parkingSlotId;
    }

    public String getSlotCode() {
        return slotCode;
    }

    public void setSlotCode(String slotCode) {
        this.slotCode = slotCode;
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

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public BigDecimal getEstimatedCharge() {
        return estimatedCharge;
    }

    public void setEstimatedCharge(BigDecimal estimatedCharge) {
        this.estimatedCharge = estimatedCharge;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
