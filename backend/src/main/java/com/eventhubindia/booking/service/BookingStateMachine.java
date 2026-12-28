package com.eventhubindia.booking.service;

import com.eventhubindia.booking.entity.Booking.BookingStatus;
import com.eventhubindia.common.exception.BusinessRuleException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Encodes the booking lifecycle as an explicit transition table, so
 * invalid moves (e.g. accepting an already-cancelled booking) are
 * rejected in one place rather than scattered checks across the service.
 *
 * REQUESTED  -> ACCEPTED, REJECTED, CANCELLED, EXPIRED
 * ACCEPTED   -> CONFIRMED, CANCELLED
 * CONFIRMED  -> COMPLETED, CANCELLED
 * REJECTED / COMPLETED / CANCELLED / EXPIRED -> terminal, no further moves
 */
@Component
public class BookingStateMachine {

    private static final Map<BookingStatus, Set<BookingStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(BookingStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(BookingStatus.REQUESTED,
                EnumSet.of(BookingStatus.ACCEPTED, BookingStatus.REJECTED, BookingStatus.CANCELLED, BookingStatus.EXPIRED));
        ALLOWED_TRANSITIONS.put(BookingStatus.ACCEPTED,
                EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(BookingStatus.CONFIRMED,
                EnumSet.of(BookingStatus.COMPLETED, BookingStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(BookingStatus.REJECTED, EnumSet.noneOf(BookingStatus.class));
        ALLOWED_TRANSITIONS.put(BookingStatus.COMPLETED, EnumSet.noneOf(BookingStatus.class));
        ALLOWED_TRANSITIONS.put(BookingStatus.CANCELLED, EnumSet.noneOf(BookingStatus.class));
        ALLOWED_TRANSITIONS.put(BookingStatus.EXPIRED, EnumSet.noneOf(BookingStatus.class));
    }

    public void assertTransitionAllowed(BookingStatus from, BookingStatus to) {
        Set<BookingStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(from, Set.of());
        if (!allowed.contains(to)) {
            throw new BusinessRuleException(
                    "Cannot move booking from " + from + " to " + to
                            + ". Allowed next states from " + from + ": " + allowed);
        }
    }
}
