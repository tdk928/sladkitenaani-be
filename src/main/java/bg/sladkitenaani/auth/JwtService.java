package bg.sladkitenaani.auth;

import bg.sladkitenaani.config.AppProperties;
import bg.sladkitenaani.user.Role;
import bg.sladkitenaani.user.UserAccount;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

	private final AppProperties properties;
	private final byte[] secret;

	public JwtService(AppProperties properties) {
		this.properties = properties;
		this.secret = properties.jwt().secret().getBytes(StandardCharsets.UTF_8);
		if (secret.length < 32) {
			throw new IllegalStateException("JWT_SECRET must be at least 32 bytes");
		}
	}

	public String issue(UserAccount user) {
		Instant expires = Instant.now().plusSeconds(properties.jwt().ttlHours() * 3600);
		JWTClaimsSet claims = new JWTClaimsSet.Builder()
				.subject(user.getId().toString())
				.claim("email", user.getEmail())
				.claim("role", user.getRole().name())
				.expirationTime(Date.from(expires))
				.issueTime(new Date())
				.build();
		SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
		try {
			jwt.sign(new MACSigner(secret));
		}
		catch (JOSEException exception) {
			throw new IllegalStateException("Could not sign token", exception);
		}
		return jwt.serialize();
	}

	public AuthUser parse(String token) {
		try {
			SignedJWT jwt = SignedJWT.parse(token);
			if (!jwt.verify(new MACVerifier(secret))) {
				throw new InvalidTokenException();
			}
			JWTClaimsSet claims = jwt.getJWTClaimsSet();
			Date expiration = claims.getExpirationTime();
			if (expiration == null || expiration.toInstant().isBefore(Instant.now())) {
				throw new InvalidTokenException();
			}
			return new AuthUser(
					UUID.fromString(claims.getSubject()),
					claims.getStringClaim("email"),
					Role.valueOf(claims.getStringClaim("role")));
		}
		catch (ParseException | JOSEException | IllegalArgumentException exception) {
			throw new InvalidTokenException();
		}
	}

	public static class InvalidTokenException extends RuntimeException {
	}
}
