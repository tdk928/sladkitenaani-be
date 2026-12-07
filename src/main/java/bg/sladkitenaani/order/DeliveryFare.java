package bg.sladkitenaani.order;

import bg.sladkitenaani.office.CityNames;
import bg.sladkitenaani.office.CourierOfficeRepository;
import bg.sladkitenaani.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class DeliveryFare {

	static final BigDecimal ECONT_OFFICE = new BigDecimal("4.49");
	static final BigDecimal ECONT_ADDRESS = new BigDecimal("6.70");
	static final BigDecimal ECONT_ADDRESS_WITHOUT_OFFICE = new BigDecimal("7.98");
	static final BigDecimal SPEEDY_OFFICE = new BigDecimal("2.77");
	static final BigDecimal SPEEDY_ADDRESS = new BigDecimal("5.33");

	private final CourierOfficeRepository offices;

	public DeliveryFare(CourierOfficeRepository offices) {
		this.offices = offices;
	}

	public QuoteView view(String city) {
		String key = CityNames.key(city);
		return new QuoteView(
				yambol(key),
				ECONT_OFFICE,
				econtAddress(key),
				SPEEDY_OFFICE,
				SPEEDY_ADDRESS);
	}

	public BigDecimal fee(DeliveryMethod method, String city) {
		String key = CityNames.key(city);
		if (yambol(key) && method != DeliveryMethod.ADDRESS) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "За Ямбол доставката е безплатна до адрес.");
		}
		if (method == DeliveryMethod.ADDRESS) {
			if (yambol(key)) {
				return new BigDecimal("0.00");
			}
			throw new ApiException(HttpStatus.BAD_REQUEST, "До адрес безплатно е само в Ямбол. За друго място избери Еконт или Спиди.");
		}
		return switch (method) {
			case ECONT_OFFICE -> ECONT_OFFICE;
			case ECONT_ADDRESS -> econtAddress(key);
			case SPEEDY_OFFICE -> SPEEDY_OFFICE;
			case SPEEDY_ADDRESS -> SPEEDY_ADDRESS;
			case ADDRESS -> new BigDecimal("0.00");
		};
	}

	private BigDecimal econtAddress(String key) {
		if (key.length() < 2 || offices.countByCourier(DeliveryMethod.ECONT_OFFICE) == 0) {
			return ECONT_ADDRESS;
		}
		boolean served = offices.countByCourierAndCityKey(DeliveryMethod.ECONT_OFFICE, key) > 0
				|| (key.length() >= 3 && offices.countByCourierAndCityKeyStartingWith(DeliveryMethod.ECONT_OFFICE, key) > 0);
		return served ? ECONT_ADDRESS : ECONT_ADDRESS_WITHOUT_OFFICE;
	}

	private static boolean yambol(String key) {
		return "ямбол".equals(key);
	}

	public record QuoteView(
			boolean yambol,
			BigDecimal econtOffice,
			BigDecimal econtAddress,
			BigDecimal speedyOffice,
			BigDecimal speedyAddress
	) {
	}
}
