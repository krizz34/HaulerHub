package com.haulerhub.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class CreateBookingRequest {

    @NotNull(message = "parkingSlotId is required")
    private Long parkingSlotId;

    @NotBlank(message = "driverName is required")
    @Size(max = 120)
    private String driverName;

    @NotBlank(message = "phoneNumber is required")
    @Size(max = 20)
    private String phoneNumber;

    @NotBlank(message = "vehicleNumber is required")
    @Size(max = 30)
    private String vehicleNumber;

    @Size(max = 255)
    private String originLocation;

    @NotNull(message = "expectedArrival is required")
    private LocalDateTime expectedArrival;

    @NotNull(message = "expectedDeparture is required")
    private LocalDateTime expectedDeparture;

    @Size(max = 500)
    private String remarks;

    public Long getParkingSlotId() {
        return parkingSlotId;
    }

    public void setParkingSlotId(Long parkingSlotId) {
        this.parkingSlotId = parkingSlotId;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getOriginLocation() {
        return originLocation;
    }

    public void setOriginLocation(String originLocation) {
        this.originLocation = originLocation;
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

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
