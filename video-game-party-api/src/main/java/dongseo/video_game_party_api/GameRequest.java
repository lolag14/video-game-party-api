package dongseo.video_game_party_api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GameRequest(
		@NotBlank(message = "name is required")
		@Size(max = 100, message = "name must be at most 100 characters")
		String name,
		@NotBlank(message = "genre is required")
		@Size(max = 50, message = "genre must be at most 50 characters")
		String genre,
		@Min(value = 1, message = "minPlayers must be at least 1")
		int minPlayers,
		@Min(value = 1, message = "maxPlayers must be at least 1")
		int maxPlayers,
		int releaseYear) {
}
