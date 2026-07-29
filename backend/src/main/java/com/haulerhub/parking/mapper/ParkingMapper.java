package com.haulerhub.parking.mapper;

import com.haulerhub.parking.dto.ParkingLotResponse;
import com.haulerhub.parking.dto.ParkingSlotResponse;
import com.haulerhub.parking.entity.ParkingLot;
import com.haulerhub.parking.entity.ParkingSlot;
import org.springframework.stereotype.Component;

@Component
public class ParkingMapper {

    public ParkingLotResponse toLotResponse(ParkingLot lot) {
        ParkingLotResponse response = new ParkingLotResponse();
        response.setId(lot.getId());
        response.setLotCode(lot.getLotCode());
        response.setName(lot.getName());
        response.setAddress(lot.getAddress());
        response.setDescription(lot.getDescription());
        response.setHourlyRate(lot.getHourlyRate());
        response.setTotalSlots(lot.getTotalSlots());
        response.setActive(lot.getActive());
        response.setCreatedDate(lot.getCreatedDate());
        response.setModifiedDate(lot.getModifiedDate());
        return response;
    }

    public ParkingSlotResponse toSlotResponse(ParkingSlot slot) {
        ParkingSlotResponse response = new ParkingSlotResponse();
        response.setId(slot.getId());
        response.setSlotCode(slot.getSlotCode());
        response.setParkingLotId(slot.getParkingLot().getId());
        response.setLotCode(slot.getParkingLot().getLotCode());
        response.setSlotName(slot.getSlotName());
        response.setSlotType(slot.getSlotType());
        response.setActive(slot.getActive());
        response.setCreatedDate(slot.getCreatedDate());
        response.setModifiedDate(slot.getModifiedDate());
        return response;
    }
}
