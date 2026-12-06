package ua.kpi.webcarcrm.testdrive.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class SlotScheduleTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 10, 12);

    @Test
    void dayHasHourlySlotsFrom09To17() {
        var slots = SlotSchedule.slotsOf(TODAY);

        assertThat(slots).hasSize(9);
        assertThat(slots.get(0)).isEqualTo(TODAY.atTime(9, 0));
        assertThat(slots.get(8)).isEqualTo(TODAY.atTime(17, 0));
    }

    @Test
    void onlyFullHoursInsideWorkingTimeAreSlotStarts() {
        assertThat(SlotSchedule.isSlotStart(TODAY.atTime(9, 0))).isTrue();
        assertThat(SlotSchedule.isSlotStart(TODAY.atTime(17, 0))).isTrue();
        assertThat(SlotSchedule.isSlotStart(TODAY.atTime(8, 0))).isFalse();
        assertThat(SlotSchedule.isSlotStart(TODAY.atTime(18, 0))).isFalse();
        assertThat(SlotSchedule.isSlotStart(TODAY.atTime(10, 30))).isFalse();
        assertThat(SlotSchedule.isSlotStart(LocalDateTime.of(2026, 10, 12, 10, 0, 1))).isFalse();
    }

    @Test
    void bookableDatesRunFromTodayToThirtyDaysAhead() {
        assertThat(SlotSchedule.isBookableDate(TODAY, TODAY)).isTrue();
        assertThat(SlotSchedule.isBookableDate(TODAY.plusDays(30), TODAY)).isTrue();
        assertThat(SlotSchedule.isBookableDate(TODAY.plusDays(31), TODAY)).isFalse();
        assertThat(SlotSchedule.isBookableDate(TODAY.minusDays(1), TODAY)).isFalse();
    }
}
