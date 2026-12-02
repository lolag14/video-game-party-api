package dongseo.video_game_party_api;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

	private final AppUserRepository users;
	private final PasswordEncoder encoder;

	public AuthService(AppUserRepository users, PasswordEncoder encoder) {
		this.users = users;
		this.encoder = encoder;
	}

	@Transactional
	public AppUser signup(String username, String password) {
		if (users.existsByUsername(username)) {
			throw new ConflictException("username " + username + " is taken");
		}
		return users.save(new AppUser(username, encoder.encode(password), "USER"));
	}
}
