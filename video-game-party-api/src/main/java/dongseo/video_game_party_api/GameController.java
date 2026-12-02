package dongseo.video_game_party_api;

import java.net.URI;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Games", description = "The game catalog")
public class GameController {

	private final GameService gameService;

	public GameController(GameService gameService) {
		this.gameService = gameService;
	}

	@Operation(summary = "Lists all games, or only the games that fit the given number of players")
	@ApiResponse(responseCode = "200", description = "Games listed")
	@ApiResponse(responseCode = "400", description = "players is not a whole number of at least 1")
	@GetMapping
	public List<GameResponse> listGames(@RequestParam(required = false) Integer players) {
		return gameService.list(players).stream()
				.map(GameResponse::from)
				.toList();
	}

	@Operation(summary = "Finds a game by id")
	@ApiResponse(responseCode = "200", description = "Game found")
	@ApiResponse(responseCode = "404", description = "Game not found")
	@GetMapping("/{id}")
	public GameResponse findGame(@PathVariable Long id) {
		return GameResponse.from(gameService.find(id));
	}

	@Operation(summary = "Creates a game and assigns it an id")
	@ApiResponse(responseCode = "201", description = "Game created, location header points to it")
	@ApiResponse(responseCode = "400", description = "Invalid fields, see fieldErrors")
	@PostMapping
	public ResponseEntity<GameResponse> addGame(@Valid @RequestBody GameRequest request) {
		Game newGame = gameService.create(request);
		return ResponseEntity
				.created(URI.create("/api/games/" + newGame.getId()))
				.body(GameResponse.from(newGame));
	}

	@Operation(summary = "Replaces an existing game")
	@ApiResponse(responseCode = "200", description = "Game updated")
	@ApiResponse(responseCode = "400", description = "Invalid fields, see fieldErrors")
	@ApiResponse(responseCode = "404", description = "Game not found")
	@PutMapping("/{id}")
	public GameResponse replaceGame(@PathVariable Long id, @Valid @RequestBody GameRequest request) {
		return GameResponse.from(gameService.update(id, request));
	}

	@Operation(summary = "Deletes a game by id")
	@ApiResponse(responseCode = "204", description = "Game deleted")
	@ApiResponse(responseCode = "404", description = "Game not found")
	@ApiResponse(responseCode = "409", description = "Game has parties")
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeGame(@PathVariable Long id) {
		gameService.delete(id);
	}
}
