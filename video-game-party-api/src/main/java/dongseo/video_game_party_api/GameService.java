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

	public List<Game> list() {
		return games.findAll(Sort.by("id"));
	}

	public Game find(Long id) {
		return games.findById(id)
				.orElseThrow(() -> new NotFoundException("game " + id + " not found"));
	}
}
