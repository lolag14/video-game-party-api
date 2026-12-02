package dongseo.video_game_party_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

class AuthServiceTest {

	private AppUserRepository users;
	private PasswordEncoder encoder;
	private JwtEncoder jwtEncoder;
	private AuthService service;
	private final AppUser mina = new AppUser("mina", "hash", "USER");

	@BeforeEach
	void setUp() {
		users = mock(AppUserRepository.class);
		encoder = mock(PasswordEncoder.class);
		jwtEncoder = mock(JwtEncoder.class);
		service = new AuthService(users, encoder, jwtEncoder, 30);
	}

	@Test
	void signupStoresAHashAndAlwaysMakesAUser() {
		when(users.existsByUsername("lucas")).thenReturn(false);
		when(encoder.encode("lucas1234")).thenReturn("hashed");
		when(users.save(any())).thenAnswer(call -> call.getArgument(0));

		AppUser saved = service.signup("lucas", "lucas1234");

		assertEquals("hashed", saved.getPasswordHash());
		assertEquals("USER", saved.getRole());
	}

	@Test
	void signupRefusesATakenName() {
		when(users.existsByUsername("mina")).thenReturn(true);

		ConflictException exception = assertThrows(ConflictException.class,
				() -> service.signup("mina", "whatever123"));

		assertEquals("username mina is taken", exception.getMessage());
		verify(users, never()).save(any());
	}

	@Test
	void loginReturnsABearerTokenThatLastsThirtyMinutes() {
		when(users.findByUsername("mina")).thenReturn(Optional.of(mina));
		when(encoder.matches("mina1234", "hash")).thenReturn(true);
		when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(
				Jwt.withTokenValue("token-value")
						.header("alg", "HS256")
						.subject("mina")
						.build());

		LoginResponse response = service.login("mina", "mina1234");

		assertEquals("token-value", response.accessToken());
		assertEquals("Bearer", response.tokenType());
		assertEquals(1800, response.expiresIn());
	}

	@Test
	void loginRefusesAWrongPassword() {
		when(users.findByUsername("mina")).thenReturn(Optional.of(mina));
		when(encoder.matches("nope", "hash")).thenReturn(false);

		assertThrows(BadCredentialsException.class, () -> service.login("mina", "nope"));
	}

	@Test
	void loginRefusesAnUnknownUser() {
		when(users.findByUsername("ghost")).thenReturn(Optional.empty());

		assertThrows(BadCredentialsException.class,
				() -> service.login("ghost", "whatever"));
	}
}
