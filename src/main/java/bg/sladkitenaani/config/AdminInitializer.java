package bg.sladkitenaani.config;

import bg.sladkitenaani.phone.PhoneNormalizer;
import bg.sladkitenaani.user.Role;
import bg.sladkitenaani.user.UserAccount;
import bg.sladkitenaani.user.UserRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer {

	static final String ADMIN_PHONE = "+359898410034";

	private final UserRepository users;
	private final PasswordEncoder passwordEncoder;
	private final AppProperties properties;

	public AdminInitializer(UserRepository users, PasswordEncoder passwordEncoder, AppProperties properties) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
		this.properties = properties;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void ensureAdmin() {
		String email = properties.admin().email().trim().toLowerCase();
		UserAccount admin = users.findFirstByRole(Role.ADMIN).orElseGet(UserAccount::new);
		if (admin.getId() == null) {
			admin.setFirstName("Теодор");
			admin.setLastName("Калев");
			admin.setPhone(PhoneNormalizer.canonicalize(ADMIN_PHONE));
			admin.setCity("Ямбол");
			admin.setRole(Role.ADMIN);
		}
		admin.setEmail(email);
		admin.setPasswordHash(passwordEncoder.encode(properties.admin().password()));
		users.save(admin);
	}
}
