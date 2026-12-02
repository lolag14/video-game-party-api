package dongseo.video_game_party_api;

public record AccountResponse(Long id, String username, String role) {

	public static AccountResponse from(AppUser user) {
		return new AccountResponse(user.getId(), user.getUsername(), user.getRole());
	}
}
