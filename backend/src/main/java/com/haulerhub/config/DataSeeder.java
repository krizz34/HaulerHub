package com.haulerhub.config;

import com.haulerhub.parking.entity.ParkingLot;
import com.haulerhub.parking.entity.ParkingSlot;
import com.haulerhub.parking.repository.ParkingLotRepository;
import com.haulerhub.parking.repository.ParkingSlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Idempotent development seed: one parking lot and one slot if not already present.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private static final String DEFAULT_LOT_CODE = "LOT-MARKET-01";
    private static final String DEFAULT_SLOT_CODE = "SLOT-A1";

    private final ParkingLotRepository parkingLotRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final boolean seedEnabled;

    public DataSeeder(
            ParkingLotRepository parkingLotRepository,
            ParkingSlotRepository parkingSlotRepository,
            @Value("${haulerhub.seed.enabled:true}") boolean seedEnabled) {
        this.parkingLotRepository = parkingLotRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }

        ParkingLot lot = parkingLotRepository.findByLotCode(DEFAULT_LOT_CODE)
                .orElseGet(this::createDefaultLot);

        if (!parkingSlotRepository.existsBySlotCode(DEFAULT_SLOT_CODE)) {
            createDefaultSlot(lot);
        } else {
            log.info("Seed slot already exists: {}", DEFAULT_SLOT_CODE);
        }
    }

    private ParkingLot createDefaultLot() {
        ParkingLot lot = new ParkingLot();
        lot.setLotCode(DEFAULT_LOT_CODE);
        lot.setName("Azadpur Market Waiting Yard");
        lot.setAddress("Near Azadpur Mandi, Delhi");
        lot.setDescription("Organized waiting and parking space for heavy vehicles near the market.");
        lot.setHourlyRate(new BigDecimal("50.00"));
        lot.setTotalSlots(1);
        lot.setActive(true);
        ParkingLot saved = parkingLotRepository.save(lot);
        log.info("Seeded parking lot: {}", saved.getLotCode());
        return saved;
    }

    private void createDefaultSlot(ParkingLot lot) {
        ParkingSlot slot = new ParkingSlot();
        slot.setSlotCode(DEFAULT_SLOT_CODE);
        slot.setParkingLot(lot);
        slot.setSlotName("Bay A1");
        slot.setSlotType("HEAVY_VEHICLE");
        slot.setActive(true);
        parkingSlotRepository.save(slot);
        log.info("Seeded parking slot: {}", DEFAULT_SLOT_CODE);
    }
}
