package com.haulerhub.booking;

import com.haulerhub.booking.service.ChargeCalculator;
import com.haulerhub.common.exception.InvalidBookingRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChargeCalculatorTest {

    private ChargeCalculator chargeCalculator;

    @BeforeEach
    void setUp() {
        chargeCalculator = new ChargeCalculator();
    }

    @Test
    void calculatesExactHourCharge() {
        LocalDateTime arrival = LocalDateTime.of(2026, 7, 28, 10, 0);
        LocalDateTime departure = LocalDateTime.of(2026, 7, 28, 12, 0);

        BigDecimal charge = chargeCalculator.calculate(arrival, departure, new BigDecimal("50.00"));

        assertEquals(new BigDecimal("100.00"), charge);
    }

    @Test
    void roundsPartialHourUp() {
        LocalDateTime arrival = LocalDateTime.of(2026, 7, 28, 10, 0);
        LocalDateTime departure = LocalDateTime.of(2026, 7, 28, 10, 30);

        BigDecimal charge = chargeCalculator.calculate(arrival, departure, new BigDecimal("50.00"));

        assertEquals(new BigDecimal("50.00"), charge);
    }

    @Test
    void rejectsInvalidDateRange() {
        LocalDateTime arrival = LocalDateTime.of(2026, 7, 28, 12, 0);
        LocalDateTime departure = LocalDateTime.of(2026, 7, 28, 10, 0);

        assertThrows(InvalidBookingRequestException.class,
                () -> chargeCalculator.calculate(arrival, departure, new BigDecimal("50.00")));
    }
}
