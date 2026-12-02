package dongseo.video_game_party_api;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

	private final AppUserRepository users;
	private final PasswordEncoder encoder;
	private final JwtEncoder jwtEncoder;
	private final long ttlMinutes;

	public AuthService(AppUserRepository users, PasswordEncoder encoder,
			JwtEncoder jwtEncoder, @Value("${app.jwt.ttl-minutes}") long ttlMinutes) {
		this.users = users;
		this.encoder = encoder;
		this.jwtEncoder = jwtEncoder;
		this.ttlMinutes = ttlMinutes;
	}

	@Transactional
	public AppUser signup(String username, String password) {
		if (users.existsByUsername(username)) {
			throw new ConflictException("username " + username + " is taken");
		}
		return users.save(new AppUser(username, encoder.encode(password), "USER"));
	}

	public LoginResponse login(String username, String password) {
		AppUser user = users.findByUsername(username)
				.orElseThrow(() -> new BadCredentialsException("wrong username or password"));
		if (!encoder.matches(password, user.getPasswordHash())) {
			throw new BadCredentialsException("wrong username or password");
		}

		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("video-game-party-api")
				.issuedAt(now)
				.expiresAt(now.plus(ttlMinutes, ChronoUnit.MINUTES))
				.subject(user.getUsername())
				.claim("role", user.getRole())
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = jwtEncoder.encode(
				JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new LoginResponse(token, "Bearer", ttlMinutes * 60);
	}
}
