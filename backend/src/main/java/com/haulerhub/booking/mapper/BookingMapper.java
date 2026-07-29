package com.haulerhub.booking.mapper;

import com.haulerhub.booking.dto.BookingResponse;
import com.haulerhub.booking.entity.BookingRequest;
import com.haulerhub.parking.entity.ParkingLot;
import com.haulerhub.parking.entity.ParkingSlot;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public BookingResponse toResponse(BookingRequest booking) {
        ParkingSlot slot = booking.getParkingSlot();
        ParkingLot lot = slot.getParkingLot();

        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setBookingReferenceNumber(booking.getBookingReferenceNumber());
        response.setParkingSlotId(slot.getId());
        response.setSlotCode(slot.getSlotCode());
        response.setSlotName(slot.getSlotName());
        response.setParkingLotId(lot.getId());
        response.setLotCode(lot.getLotCode());
        response.setLotName(lot.getName());
        response.setDriverName(booking.getDriverName());
        response.setPhoneNumber(booking.getPhoneNumber());
        response.setVehicleNumber(booking.getVehicleNumber());
        response.setOriginLocation(booking.getOriginLocation());
        response.setExpectedArrival(booking.getExpectedArrival());
        response.setExpectedDeparture(booking.getExpectedDeparture());
        response.setEstimatedCharge(booking.getEstimatedCharge());
        response.setStatus(booking.getStatus());
        response.setRemarks(booking.getRemarks());
        response.setCreatedDate(booking.getCreatedDate());
        response.setModifiedDate(booking.getModifiedDate());
        return response;
    }
}
