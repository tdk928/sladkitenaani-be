package bg.sladkitenaani.time;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class ShopDates {

	public static final DateTimeFormatter DAY_MONTH_YEAR = DateTimeFormatter.ofPattern("dd.MM.yyyy");
	public static final ZoneId SOFIA = ZoneId.of("Europe/Sofia");

	private ShopDates() {
	}

	public static String format(LocalDate date) {
		return date.format(DAY_MONTH_YEAR);
	}

	public static String format(Instant instant) {
		return DAY_MONTH_YEAR.format(instant.atZone(SOFIA));
	}
}
