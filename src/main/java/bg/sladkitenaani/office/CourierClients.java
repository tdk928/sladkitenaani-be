package bg.sladkitenaani.office;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;

@Component
public class CourierClients {

	private static final Logger log = LoggerFactory.getLogger(CourierClients.class);
	private static final String LETTERS = "абвгдежзийклмнопрстуфхцчшщъьюяabcdefghijklmnopqrstuvwxyz";

	private final RestClient http;
	private final JsonMapper json = JsonMapper.builder().build();

	public CourierClients() {
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Duration.ofSeconds(5));
		factory.setReadTimeout(Duration.ofSeconds(40));
		this.http = RestClient.builder()
				.requestFactory(factory)
				.defaultHeader("User-Agent", "Mozilla/5.0")
				.build();
	}

	public List<OfficeDraft> econt() {
		JsonNode body = http.post()
				.uri("https://ee.econt.com/services/Nomenclatures/NomenclaturesService.getOffices.json")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("countryCode", "BGR"))
				.retrieve()
				.body(JsonNode.class);
		List<OfficeDraft> drafts = new ArrayList<>();
		if (body == null) {
			return drafts;
		}
		for (JsonNode office : body.path("offices")) {
			String name = text(office, "name");
			JsonNode address = office.path("address");
			String city = text(address.path("city"), "name");
			if (name.isBlank() || city.isBlank()) {
				continue;
			}
			drafts.add(new OfficeDraft(office.path("id").asText(), name, city, text(address, "fullAddress")));
		}
		log.info("Econt returned {} offices", drafts.size());
		return drafts;
	}

	public List<OfficeDraft> speedy() {
		Map<String, String> names = new LinkedHashMap<>();
		for (int index = 0; index < LETTERS.length(); index++) {
			String letter = LETTERS.substring(index, index + 1);
			try {
				collect(names, letter);
			}
			catch (RuntimeException exception) {
				log.warn("Speedy search for '{}' failed: {}", letter, exception.getMessage());
			}
		}
		log.info("Speedy search found {} offices", names.size());
		List<OfficeDraft> drafts = new ArrayList<>();
		Semaphore gate = new Semaphore(8);
		try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
			List<Future<OfficeDraft>> waiting = new ArrayList<>();
			for (var entry : names.entrySet()) {
				waiting.add(executor.submit(() -> {
					try {
						gate.acquire();
						try {
							return detail(entry.getKey(), entry.getValue());
						}
						finally {
							gate.release();
						}
					}
					catch (Exception exception) {
						log.warn("Speedy office {} kept without address: {}", entry.getKey(), exception.getMessage());
						return fallback(entry.getKey(), entry.getValue());
					}
				}));
			}
			for (Future<OfficeDraft> future : waiting) {
				drafts.add(future.get());
			}
		}
		catch (Exception exception) {
			throw new IllegalStateException("Speedy offices were not loaded", exception);
		}
		return drafts;
	}

	private void collect(Map<String, String> names, String letter) {
		JsonNode body = http.get()
				.uri("https://services.speedy.bg/officesmap_v2/api/searchOffices.php?countryId=100&lang=bg&limit=5000&query={query}", letter)
				.retrieve()
				.body(JsonNode.class);
		if (body == null) {
			return;
		}
		for (JsonNode office : body.path("offices")) {
			String id = office.path("officeId").asText();
			String name = text(office, "name");
			if (!id.isBlank() && !name.isBlank()) {
				names.putIfAbsent(id, name);
			}
		}
	}

	private OfficeDraft detail(String id, String fallbackName) {
		try {
			String raw = http.post()
					.uri("https://services.speedy.bg/officesmap_v2/getOfficeDetails.php")
					.contentType(MediaType.APPLICATION_JSON)
					.body(Map.of("officeId", Integer.parseInt(id)))
					.retrieve()
					.body(String.class);
			JsonNode body = json.readTree(raw);
			JsonNode office = body == null ? null : body.path("office");
			if (office == null || office.isMissingNode() || office.isNull()) {
				return fallback(id, fallbackName);
			}
			JsonNode address = office.path("address");
			String city = text(address, "siteName");
			String line = text(address, "fullAddressString");
			String name = text(office, "name");
			if (name.isBlank()) {
				name = fallbackName;
			}
			if (city.isBlank()) {
				city = cityFromName(name);
			}
			return new OfficeDraft(id, name, city, line);
		}
		catch (RuntimeException exception) {
			log.warn("Speedy office {} kept without address: {}", id, exception.getMessage());
			return fallback(id, fallbackName);
		}
	}

	private static OfficeDraft fallback(String id, String name) {
		return new OfficeDraft(id, name, cityFromName(name), "");
	}

	private static String cityFromName(String name) {
		String[] parts = name.split("\\s+[\\-–—]\\s+", 2);
		return parts[0].trim();
	}

	private static String text(JsonNode node, String field) {
		JsonNode value = node.path(field);
		return value.isMissingNode() || value.isNull() ? "" : value.asText("").trim();
	}
}
