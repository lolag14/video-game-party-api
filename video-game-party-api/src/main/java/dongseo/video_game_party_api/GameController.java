package dongseo.video_game_party_api;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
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

	@PostMapping
	public ResponseEntity<GameResponse> addGame(@Valid @RequestBody GameRequest request) {
		Game newGame = gameService.create(request);
		return ResponseEntity
				.created(URI.create("/api/games/" + newGame.getId()))
				.body(GameResponse.from(newGame));
	}

	@PutMapping("/{id}")
	public GameResponse replaceGame(@PathVariable Long id, @Valid @RequestBody GameRequest request) {
		return GameResponse.from(gameService.update(id, request));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeGame(@PathVariable Long id) {
		gameService.delete(id);
	}
}
