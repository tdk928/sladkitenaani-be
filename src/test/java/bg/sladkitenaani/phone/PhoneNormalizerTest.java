package bg.sladkitenaani.phone;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PhoneNormalizerTest {

	@Test
	void nationalAndInternationalNumbersAreTheSameSubscriber() {
		assertThat(PhoneNormalizer.canonicalize("0898410034")).isEqualTo("+359898410034");
		assertThat(PhoneNormalizer.canonicalize("+359898410034")).isEqualTo("+359898410034");
		assertThat(PhoneNormalizer.canonicalize("00359 898 410 034")).isEqualTo("+359898410034");
		assertThat(PhoneNormalizer.canonicalize("359-898-410-034")).isEqualTo("+359898410034");
	}

	@Test
	void lookupIncludesBothSpellings() {
		assertThat(PhoneNormalizer.lookupKeys("0898 410 034"))
				.containsExactly("+359898410034", "0898410034", "359898410034");
	}

	@Test
	void rejectsGarbage() {
		assertThatThrownBy(() -> PhoneNormalizer.canonicalize("не е телефон"))
				.isInstanceOf(InvalidPhoneException.class);
		assertThatThrownBy(() -> PhoneNormalizer.canonicalize("123"))
				.isInstanceOf(InvalidPhoneException.class);
	}
}
