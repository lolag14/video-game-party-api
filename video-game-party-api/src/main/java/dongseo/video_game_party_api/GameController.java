package dongseo.video_game_party_api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games")
public class GameController {

	private final GameService gameService;

	public GameController(GameService gameService) {
		this.gameService = gameService;
	}

	@GetMapping
	public List<GameResponse> listGames(@RequestParam(required = false) Integer players) {
		return gameService.list(players).stream()
				.map(GameResponse::from)
				.toList();
	}

	@GetMapping("/{id}")
	public GameResponse findGame(@PathVariable Long id) {
		return GameResponse.from(gameService.find(id));
	}
}
