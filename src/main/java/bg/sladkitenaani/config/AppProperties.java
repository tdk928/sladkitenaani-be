package bg.sladkitenaani.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Admin admin, Mail mail, Cors cors, Offices offices, Media media, Shop shop) {

	public record Jwt(String secret, long ttlMinutes) {
	}

	public record Admin(String email, String password) {
	}

	public record Mail(boolean enabled, String from, String adminTo) {
	}

	public record Cors(List<String> allowedOrigins) {
	}

	public record Offices(boolean syncOnStartup) {
	}

	public record Media(String directory) {
	}

	public record Shop(String phone) {
	}
}
