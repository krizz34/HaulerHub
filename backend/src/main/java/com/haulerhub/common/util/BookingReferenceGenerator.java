package com.haulerhub.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates human-readable booking reference numbers, e.g. HH-20260728-4831.
 */
public final class BookingReferenceGenerator {

    private static final DateTimeFormatter DATE_PART = DateTimeFormatter.ofPattern("yyyyMMdd");

    private BookingReferenceGenerator() {
    }

    public static String generate() {
        String datePart = LocalDateTime.now().format(DATE_PART);
        int randomPart = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "HH-" + datePart + "-" + randomPart;
    }
}
