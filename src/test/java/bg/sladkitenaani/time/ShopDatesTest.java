package bg.sladkitenaani.time;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShopDatesTest {

	@Test
	void formatsCalendarDateAsDayMonthYear() {
		assertEquals("07.12.2026", ShopDates.format(LocalDate.of(2026, 12, 7)));
	}

	@Test
	void formatsInstantInSofia() {
		assertEquals("05.12.2026", ShopDates.format(Instant.parse("2026-12-05T15:15:01Z")));
		assertEquals("06.12.2026", ShopDates.format(Instant.parse("2026-12-05T22:30:00Z")));
	}
}
