package bg.sladkitenaani.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Акаунт")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/auth/register")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Регистрация с имейл и парола")
	public AuthDtos.AuthResponse register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
		return authService.register(request);
	}

	@PostMapping("/auth/login")
	@Operation(summary = "Вход с имейл и парола")
	public AuthDtos.AuthResponse login(@Valid @RequestBody AuthDtos.LoginRequest request) {
		return authService.login(request);
	}

	@PostMapping("/auth/logout")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Изход. Токенът е stateless и се изтрива в браузъра.")
	public void logout() {
	}

	@GetMapping("/users/me")
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Профил за автоматично попълване на поръчката")
	public AuthDtos.ProfileResponse me(@AuthenticationPrincipal AuthUser current) {
		return authService.profile(current);
	}

	@PatchMapping("/users/me")
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Промяна на имена, телефон, град и адрес")
	public AuthDtos.ProfileResponse update(
			@AuthenticationPrincipal AuthUser current,
			@Valid @RequestBody AuthDtos.ProfileUpdateRequest request) {
		return authService.updateProfile(current, request);
	}
}
