package ua.kpi.webcarcrm.testdrive.dto;

import java.time.LocalDateTime;

/**
 * One-hour test-drive slot.
 *
 * @param startsAt  slot start, dealership local time
 * @param available whether the client can book it (in the future and not taken)
 */
public record SlotDto(LocalDateTime startsAt, boolean available) {
}
