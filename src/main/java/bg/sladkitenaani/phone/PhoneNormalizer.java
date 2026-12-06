package bg.sladkitenaani.phone;

import java.util.List;

/**
 * Mobile numbers are stored as +3598[789] and seven more digits.
 * 087, 088 and 089 are the same kind of number: a subscriber can keep the digits after changing operator.
 * A leading 0 and the country code are the same subscriber, so lookup checks both spellings.
 */
public final class PhoneNormalizer {

	private PhoneNormalizer() {
	}

	public static String canonicalize(String raw) {
		String digits = digits(raw);
		if (digits.startsWith("00")) {
			digits = digits.substring(2);
		}
		if (digits.startsWith("0")) {
			digits = "359" + digits.substring(1);
		}
		if (!digits.matches("3598[789]\\d{7}")) {
			throw new InvalidPhoneException();
		}
		return "+" + digits;
	}

	public static List<String> lookupKeys(String raw) {
		String canonical = canonicalize(raw);
		String international = canonical.substring(1);
		String national = "0" + international.substring(3);
		return List.of(canonical, national, international);
	}

	private static String digits(String raw) {
		if (raw == null || raw.isBlank()) {
			throw new InvalidPhoneException();
		}
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < raw.length(); i++) {
			char c = raw.charAt(i);
			if (c == '+' && out.isEmpty()) {
				continue;
			}
			if (Character.isDigit(c)) {
				out.append(c);
				continue;
			}
			if (c == ' ' || c == '-' || c == '(' || c == ')') {
				continue;
			}
			throw new InvalidPhoneException();
		}
		if (out.isEmpty()) {
			throw new InvalidPhoneException();
		}
		return out.toString();
	}
}
