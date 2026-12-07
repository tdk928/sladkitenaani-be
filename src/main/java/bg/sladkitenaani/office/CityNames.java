package bg.sladkitenaani.office;

import java.util.Locale;

public final class CityNames {

	private static final Locale BULGARIAN = Locale.forLanguageTag("bg");

	private CityNames() {
	}

	public static boolean cyrillic(String raw) {
		String place = raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
		return place.matches("\\p{IsCyrillic}+(?: \\p{IsCyrillic}+)*");
	}

	public static String key(String raw) {
		if (raw == null) {
			return "";
		}
		String value = raw.trim().toLowerCase(BULGARIAN).replaceAll("\\s+", " ");
		for (String prefix : new String[] {"гр.", "град", "с.", "село"}) {
			if (value.startsWith(prefix + " ")) {
				value = value.substring(prefix.length() + 1).trim();
			}
		}
		return value;
	}
}
