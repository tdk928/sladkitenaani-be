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
			@Size(max = 80) String middleName,
			@NotBlank @Size(max = 80) String lastName,
			@NotBlank @Email @Size(max = 255) String email,
			@NotBlank @Size(min = 8, max = 72) String password,
			@NotBlank @Size(max = 40) String phone,
			@NotBlank @Size(max = 120) String city,
			@Size(max = 240) String address
	) {
	}

	public record LoginRequest(
			@NotBlank @Email String email,
			@NotBlank String password
	) {
	}

	public record AuthResponse(String token, ProfileResponse profile) {
	}

	public record ProfileResponse(
			String id,
			String firstName,
			String middleName,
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
					user.getMiddleName(),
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
			@Size(max = 80) String middleName,
			@NotBlank @Size(max = 80) String lastName,
			@NotBlank @Size(max = 40) String phone,
			@NotBlank @Size(max = 120) String city,
			@Size(max = 240) String address
	) {
	}
}
