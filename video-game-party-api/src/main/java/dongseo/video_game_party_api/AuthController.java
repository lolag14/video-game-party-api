package dongseo.video_game_party_api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	public AccountResponse signup(@Valid @RequestBody SignupRequest request) {
		return AccountResponse.from(
				authService.signup(request.username(), request.password()));
	}

	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request.username(), request.password());
	}

	@GetMapping("/me")
	public CurrentAccountResponse me(Authentication authentication) {
		return new CurrentAccountResponse(authentication.getName(),
				authentication.getAuthorities().stream()
						.filter(authority -> authority.getAuthority().startsWith("ROLE_"))
						.map(GrantedAuthority::getAuthority)
						.toList());
	}
}
