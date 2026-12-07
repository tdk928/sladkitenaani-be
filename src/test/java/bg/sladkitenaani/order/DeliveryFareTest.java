package bg.sladkitenaani.order;

import bg.sladkitenaani.office.CourierOfficeRepository;
import bg.sladkitenaani.web.ApiException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DeliveryFareTest {

	@Test
	void yambolDoorIsFreeAndOtherTownsUseTheParcelTariff() {
		CourierOfficeRepository offices = mock(CourierOfficeRepository.class);
		when(offices.countByCourier(DeliveryMethod.ECONT_OFFICE)).thenReturn(10L);
		when(offices.countByCourierAndCityKey(DeliveryMethod.ECONT_OFFICE, "пловдив")).thenReturn(3L);
		when(offices.countByCourierAndCityKey(DeliveryMethod.ECONT_OFFICE, "селище")).thenReturn(0L);
		when(offices.countByCourierAndCityKeyStartingWith(DeliveryMethod.ECONT_OFFICE, "селище")).thenReturn(0L);
		DeliveryFare fares = new DeliveryFare(offices);

		when(offices.countByCourierAndCityKey(DeliveryMethod.ECONT_OFFICE, "ямбол")).thenReturn(2L);
		assertEquals(new BigDecimal("0.00"), fares.fee(DeliveryMethod.ADDRESS, "Ямбол"));
		assertEquals("За Ямбол доставката е безплатна до адрес.",
				assertThrows(ApiException.class, () -> fares.fee(DeliveryMethod.ECONT_ADDRESS, "Ямбол")).getMessage());
		assertThrows(ApiException.class, () -> fares.fee(DeliveryMethod.SPEEDY_ADDRESS, "Ямбол"));
		assertThrows(ApiException.class, () -> fares.fee(DeliveryMethod.ECONT_OFFICE, "Ямбол"));
		assertThrows(ApiException.class, () -> fares.fee(DeliveryMethod.SPEEDY_OFFICE, "Ямбол"));
		assertEquals(new BigDecimal("4.49"), fares.fee(DeliveryMethod.ECONT_OFFICE, "София"));
		assertEquals(new BigDecimal("2.77"), fares.fee(DeliveryMethod.SPEEDY_OFFICE, "София"));
		assertEquals(new BigDecimal("5.33"), fares.fee(DeliveryMethod.SPEEDY_ADDRESS, "София"));
		assertEquals(new BigDecimal("6.70"), fares.fee(DeliveryMethod.ECONT_ADDRESS, "Пловдив"));
		assertEquals(new BigDecimal("7.98"), fares.fee(DeliveryMethod.ECONT_ADDRESS, "Селище"));
		assertThrows(ApiException.class, () -> fares.fee(DeliveryMethod.ADDRESS, "Пловдив"));
	}
}
