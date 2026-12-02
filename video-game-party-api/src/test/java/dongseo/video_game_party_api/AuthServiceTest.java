package dongseo.video_game_party_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

	private AppUserRepository users;
	private PasswordEncoder encoder;
	private AuthService service;

	@BeforeEach
	void setUp() {
		users = mock(AppUserRepository.class);
		encoder = mock(PasswordEncoder.class);
		service = new AuthService(users, encoder);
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
}
