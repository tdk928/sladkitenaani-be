package bg.sladkitenaani.office;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CityNamesTest {

	@Test
	void stripsTheSettlementPrefixAndCase() {
		assertEquals("ямбол", CityNames.key("  гр. Ямбол "));
		assertEquals("софия", CityNames.key("СОФИЯ"));
		assertEquals("айтос", CityNames.key("село Айтос"));
		assertTrue(CityNames.cyrillic("Велико Търново"));
		assertFalse(CityNames.cyrillic("Sofia"));
		assertFalse(CityNames.cyrillic("Ямбол 1"));
	}
}
