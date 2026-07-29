package com.haulerhub.parking.repository;

import com.haulerhub.parking.entity.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

    Optional<ParkingSlot> findBySlotCode(String slotCode);

    List<ParkingSlot> findByParkingLotIdAndActiveTrue(Long parkingLotId);

    List<ParkingSlot> findByActiveTrue();

    boolean existsBySlotCode(String slotCode);
}
