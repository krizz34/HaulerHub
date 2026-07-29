package com.haulerhub.parking.repository;

import com.haulerhub.parking.entity.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParkingLotRepository extends JpaRepository<ParkingLot, Long> {

    Optional<ParkingLot> findByLotCode(String lotCode);

    List<ParkingLot> findByActiveTrue();

    boolean existsByLotCode(String lotCode);
}
