package bg.sladkitenaani.office;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CityNamesTest {

	@Test
	void stripsTheSettlementPrefixAndCase() {
		assertEquals("ямбол", CityNames.key("  гр. Ямбол "));
		assertEquals("софия", CityNames.key("СОФИЯ"));
		assertEquals("айтос", CityNames.key("село Айтос"));
	}
}
