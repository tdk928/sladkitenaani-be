package bg.sladkitenaani.auth;

import bg.sladkitenaani.order.OrderRepository;
import bg.sladkitenaani.phone.PhoneNormalizer;
import bg.sladkitenaani.user.Role;
import bg.sladkitenaani.user.UserAccount;
import bg.sladkitenaani.user.UserRepository;
import bg.sladkitenaani.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

	private final UserRepository users;
	private final OrderRepository orders;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(UserRepository users, OrderRepository orders, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.users = users;
		this.orders = orders;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	@Transactional
	public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
		String email = request.email().trim().toLowerCase();
		String phone = PhoneNormalizer.canonicalize(request.phone());
		if (users.existsByEmailIgnoreCase(email)) {
			throw new ApiException(HttpStatus.CONFLICT, "Този имейл вече е регистриран.");
		}
		if (users.existsByPhone(phone)) {
			throw new ApiException(HttpStatus.CONFLICT, "Този телефон вече е регистриран.");
		}
		UserAccount user = new UserAccount();
		user.setFirstName(request.firstName().trim());
		user.setMiddleName(blankToNull(request.middleName()));
		user.setLastName(request.lastName().trim());
		user.setEmail(email);
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.setPhone(phone);
		user.setCity(request.city().trim());
		user.setAddress(blankToNull(request.address()));
		user.setRole(Role.CUSTOMER);
		users.save(user);
		orders.attachUnassigned(user, phone);
		return token(user);
	}

	@Transactional(readOnly = true)
	public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
		UserAccount user = users.findByEmailIgnoreCase(request.email().trim())
				.filter(found -> passwordEncoder.matches(request.password(), found.getPasswordHash()))
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Грешен имейл или парола."));
		return token(user);
	}

	@Transactional(readOnly = true)
	public AuthDtos.ProfileResponse profile(AuthUser current) {
		return AuthDtos.ProfileResponse.from(load(current));
	}

	@Transactional
	public AuthDtos.ProfileResponse updateProfile(AuthUser current, AuthDtos.ProfileUpdateRequest request) {
		UserAccount user = load(current);
		String phone = PhoneNormalizer.canonicalize(request.phone());
		users.findByPhoneFlexible(phone)
				.filter(other -> !other.getId().equals(user.getId()))
				.ifPresent(other -> {
					throw new ApiException(HttpStatus.CONFLICT, "Този телефон вече е регистриран.");
				});
		user.setFirstName(request.firstName().trim());
		user.setMiddleName(blankToNull(request.middleName()));
		user.setLastName(request.lastName().trim());
		user.setPhone(phone);
		user.setCity(request.city().trim());
		user.setAddress(blankToNull(request.address()));
		return AuthDtos.ProfileResponse.from(user);
	}

	private UserAccount load(AuthUser current) {
		return users.findById(current.id())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Профилът вече не съществува."));
	}

	private AuthDtos.AuthResponse token(UserAccount user) {
		return new AuthDtos.AuthResponse(jwtService.issue(user), AuthDtos.ProfileResponse.from(user));
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
