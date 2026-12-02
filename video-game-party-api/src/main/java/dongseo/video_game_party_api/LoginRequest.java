package dongseo.video_game_party_api;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
		@NotBlank(message = "username is required") String username,
		@NotBlank(message = "password is required") String password) {
}
