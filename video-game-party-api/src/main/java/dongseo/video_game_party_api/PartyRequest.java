package dongseo.video_game_party_api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record PartyRequest(
		@NotBlank(message = "name is required")
		@Size(max = 100, message = "name must be at most 100 characters")
		String name,
		@NotNull(message = "startTime is required")
		LocalDateTime startTime,
		@Min(value = 1, message = "partySize must be at least 1")
		int partySize) {
}
