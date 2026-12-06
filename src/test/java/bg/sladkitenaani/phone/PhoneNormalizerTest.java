package bg.sladkitenaani.phone;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PhoneNormalizerTest {

	@Test
	void nationalAndInternationalNumbersAreTheSameSubscriber() {
		assertThat(PhoneNormalizer.canonicalize("0898123456")).isEqualTo("+359898123456");
		assertThat(PhoneNormalizer.canonicalize("0888123456")).isEqualTo("+359888123456");
		assertThat(PhoneNormalizer.canonicalize("0878123456")).isEqualTo("+359878123456");
		assertThat(PhoneNormalizer.canonicalize("+359898123456")).isEqualTo("+359898123456");
		assertThat(PhoneNormalizer.canonicalize("00359 898 123 456")).isEqualTo("+359898123456");
		assertThat(PhoneNormalizer.canonicalize("359-898-123-456")).isEqualTo("+359898123456");
	}

	@Test
	void lookupIncludesBothSpellings() {
		assertThat(PhoneNormalizer.lookupKeys("0898 123 456"))
				.containsExactly("+359898123456", "0898123456", "359898123456");
	}

	@Test
	void rejectsGarbage() {
		assertThatThrownBy(() -> PhoneNormalizer.canonicalize("не е телефон"))
				.isInstanceOf(InvalidPhoneException.class);
		assertThatThrownBy(() -> PhoneNormalizer.canonicalize("123"))
				.isInstanceOf(InvalidPhoneException.class);
		assertThatThrownBy(() -> PhoneNormalizer.canonicalize("0868123456"))
				.isInstanceOf(InvalidPhoneException.class);
	}
}
