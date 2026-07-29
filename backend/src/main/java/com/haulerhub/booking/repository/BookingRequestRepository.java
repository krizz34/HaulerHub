package com.haulerhub.booking.repository;

import com.haulerhub.booking.entity.BookingRequest;
import com.haulerhub.common.constants.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRequestRepository extends JpaRepository<BookingRequest, Long> {

    Optional<BookingRequest> findByBookingReferenceNumber(String bookingReferenceNumber);

    boolean existsByBookingReferenceNumber(String bookingReferenceNumber);

    List<BookingRequest> findAllByOrderByCreatedDateDesc();

    List<BookingRequest> findByStatusOrderByCreatedDateDesc(BookingStatus status);

    /**
     * Finds bookings that occupy the slot during [arrival, departure).
     * Overlap rule: existingArrival &lt; requestedDeparture AND existingDeparture &gt; requestedArrival.
     * Only statuses that still reserve the slot are considered (PENDING, APPROVED, ARRIVED).
     */
    @Query("""
            SELECT b FROM BookingRequest b
            WHERE b.parkingSlot.id = :slotId
              AND b.status IN :blockingStatuses
              AND b.expectedArrival < :departure
              AND b.expectedDeparture > :arrival
            """)
    List<BookingRequest> findOverlappingBookings(
            @Param("slotId") Long slotId,
            @Param("arrival") LocalDateTime arrival,
            @Param("departure") LocalDateTime departure,
            @Param("blockingStatuses") List<BookingStatus> blockingStatuses);
}
