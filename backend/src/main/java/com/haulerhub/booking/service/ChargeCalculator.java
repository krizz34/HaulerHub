package com.haulerhub.booking.service;

import com.haulerhub.common.exception.InvalidBookingRequestException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Calculates estimated parking charges from arrival/departure and hourly rate.
 * Duration is rounded up to the next full hour (minimum 1 hour).
 */
@Component
public class ChargeCalculator {

    public BigDecimal calculate(LocalDateTime arrival, LocalDateTime departure, BigDecimal hourlyRate) {
        if (arrival == null || departure == null) {
            throw new InvalidBookingRequestException("Arrival and departure times are required");
        }
        if (!departure.isAfter(arrival)) {
            throw new InvalidBookingRequestException("Expected departure must be after expected arrival");
        }
        if (hourlyRate == null || hourlyRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidBookingRequestException("Hourly rate must be non-negative");
        }

        long minutes = Duration.between(arrival, departure).toMinutes();
        long hours = (minutes + 59) / 60;
        if (hours < 1) {
            hours = 1;
        }

        return hourlyRate
                .multiply(BigDecimal.valueOf(hours))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
