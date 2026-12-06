package ua.kpi.webcarcrm.testdrive.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Working-hours rules for test-drive slots: hourly slots starting 09:00 ... 17:00
 * (the last one ends at 18:00), bookable up to {@value #BOOKING_HORIZON_DAYS} days ahead.
 */
final class SlotSchedule {

    static final int FIRST_SLOT_HOUR = 9;
    static final int LAST_SLOT_HOUR = 17;
    static final int BOOKING_HORIZON_DAYS = 30;

    private SlotSchedule() {
    }

    /** All slot start times of the given day, in order. */
    static List<LocalDateTime> slotsOf(LocalDate date) {
        List<LocalDateTime> slots = new ArrayList<>();
        for (int hour = FIRST_SLOT_HOUR; hour <= LAST_SLOT_HOUR; hour++) {
            slots.add(date.atTime(hour, 0));
        }
        return slots;
    }

    /** Whether the time is exactly the start of a slot (on the hour, within working hours). */
    static boolean isSlotStart(LocalDateTime time) {
        LocalTime t = time.toLocalTime();
        return t.getMinute() == 0 && t.getSecond() == 0 && t.getNano() == 0
                && t.getHour() >= FIRST_SLOT_HOUR && t.getHour() <= LAST_SLOT_HOUR;
    }

    /** Whether the date is today or later, but not beyond the booking horizon. */
    static boolean isBookableDate(LocalDate date, LocalDate today) {
        return !date.isBefore(today) && !date.isAfter(today.plusDays(BOOKING_HORIZON_DAYS));
    }
}
