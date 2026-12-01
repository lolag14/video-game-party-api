package dongseo.video_game_party_api;

public record GameResponse(Long id, String name, String genre,
		int minPlayers, int maxPlayers, int releaseYear) {

	public static GameResponse from(Game game) {
		return new GameResponse(game.getId(), game.getName(), game.getGenre(),
				game.getMinPlayers(), game.getMaxPlayers(), game.getReleaseYear());
	}
}
