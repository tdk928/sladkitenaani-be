package bg.sladkitenaani.auth;

import bg.sladkitenaani.user.UserAccount;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

	private AuthDtos() {
	}

	public record RegisterRequest(
			@NotBlank @Size(max = 80) String firstName,
			@NotBlank @Size(max = 80) String lastName,
			@NotBlank(message = "Напиши имейл.") @Email(message = "Напиши валиден имейл.") @Size(max = 255) String email,
			@NotBlank(message = "Напиши парола.") @Size(min = 6, max = 72, message = "Паролата трябва да е поне 6 символа.") String password,
			@NotBlank @Size(max = 40) String phone,
			@Size(max = 120) String city,
			@Size(max = 1000) String address
	) {
	}

	public record LoginRequest(
			@NotBlank(message = "Напиши имейл.") @Email(message = "Напиши валиден имейл.") @Size(max = 255) String email,
			@NotBlank(message = "Напиши парола.") @Size(min = 6, max = 72, message = "Паролата трябва да е поне 6 символа.") String password
	) {
	}

	public record AuthResponse(String token, ProfileResponse profile) {
	}

	public record ProfileResponse(
			String id,
			String firstName,
			String lastName,
			String email,
			String phone,
			String city,
			String address,
			String role
	) {
		public static ProfileResponse from(UserAccount user) {
			return new ProfileResponse(
					user.getId().toString(),
					user.getFirstName(),
					user.getLastName(),
					user.getEmail(),
					user.getPhone(),
					user.getCity(),
					user.getAddress(),
					user.getRole().name());
		}
	}

	public record ProfileUpdateRequest(
			@NotBlank @Size(max = 80) String firstName,
			@NotBlank @Size(max = 80) String lastName,
			@NotBlank @Size(max = 40) String phone,
			@NotBlank @Size(max = 120) String city,
			@Size(max = 1000) String address
	) {
	}
}
