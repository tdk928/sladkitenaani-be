package bg.sladkitenaani.office;

import bg.sladkitenaani.order.DeliveryMethod;
import bg.sladkitenaani.web.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OfficeCatalog {

	private static final Logger log = LoggerFactory.getLogger(OfficeCatalog.class);

	private final CourierOfficeRepository offices;

	public OfficeCatalog(CourierOfficeRepository offices) {
		this.offices = offices;
	}

	@Transactional(readOnly = true)
	public List<CourierOffice> list(DeliveryMethod courier, String city) {
		if (!courier.toOffice()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Изберете куриер.");
		}
		if (offices.countByCourier(courier) == 0) {
			throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Офисите още се зареждат. Опитай след малко.");
		}
		String key = CityNames.key(city);
		if (key.length() < 2) {
			return List.of();
		}
		List<CourierOffice> exact = offices.findByCourierAndCityKeyOrderByNameAsc(courier, key);
		if (!exact.isEmpty() || key.length() < 3) {
			return exact;
		}
		return offices.findByCourierAndCityKeyStartingWithOrderByNameAsc(courier, key);
	}

	@Transactional(readOnly = true)
	public void require(DeliveryMethod courier, String city, String officeName) {
		requireOffice(courier, city, officeName);
	}

	@Transactional(readOnly = true)
	public CourierOffice requireOffice(DeliveryMethod courier, String city, String officeName) {
		if (!courier.toOffice()) {
			return null;
		}
		String name = officeName == null ? "" : officeName.trim();
		return list(courier, city).stream()
				.filter(office -> office.getName().equals(name))
				.findFirst()
				.orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Изберете офис от списъка за това населено място."));
	}

	@Transactional
	public void replace(DeliveryMethod courier, List<OfficeDraft> drafts) {
		if (drafts.isEmpty()) {
			log.warn("Kept the old {} offices because the new list was empty", courier);
			return;
		}
		Map<String, CourierOffice> existing = new HashMap<>();
		for (CourierOffice office : offices.findByCourier(courier)) {
			existing.put(office.getExternalId(), office);
		}
		Set<String> seen = new HashSet<>();
		List<CourierOffice> saving = new ArrayList<>();
		for (OfficeDraft draft : drafts) {
			if (draft.externalId() == null || draft.externalId().isBlank() || draft.name().isBlank() || draft.city().isBlank()) {
				continue;
			}
			String externalId = limit(draft.externalId(), 40);
			if (!seen.add(externalId)) {
				continue;
			}
			CourierOffice office = existing.getOrDefault(externalId, new CourierOffice());
			office.setCourier(courier);
			office.setExternalId(externalId);
			office.setName(limit(draft.name().trim(), 200));
			office.setCity(limit(draft.city().trim(), 120));
			office.setCityKey(limit(CityNames.key(draft.city()), 120));
			office.setAddress(limit(draft.address() == null ? "" : draft.address().trim(), 400));
			saving.add(office);
		}
		if (saving.isEmpty()) {
			return;
		}
		offices.saveAll(saving);
		offices.deleteByCourierAndExternalIdNotIn(courier, seen);
		log.info("Stored {} {} offices", saving.size(), courier);
	}

	private static String limit(String value, int max) {
		return value.length() <= max ? value : value.substring(0, max);
	}
}
