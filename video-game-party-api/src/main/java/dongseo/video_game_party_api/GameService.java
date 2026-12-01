package dongseo.video_game_party_api;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameService {

	private final GameRepository games;

	public GameService(GameRepository games) {
		this.games = games;
	}

	public List<Game> list(Integer players) {
		if (players == null) {
			return games.findAll(Sort.by("id"));
		}
		if (players < 1) {
			throw new IllegalArgumentException("players must be a whole number of at least 1");
		}
		return games.findByPlayers(players);
	}

	public Game find(Long id) {
		return games.findById(id)
				.orElseThrow(() -> new NotFoundException("game " + id + " not found"));
	}
}
