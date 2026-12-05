package dongseo.video_game_party_api;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameService {

	private final GameRepository games;
	private final PartyRepository parties;

	public GameService(GameRepository games, PartyRepository parties) {
		this.games = games;
		this.parties = parties;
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

	public Game create(GameRequest request) {
		checkRange(request.minPlayers(), request.maxPlayers());
		return games.save(new Game(null, request.name(), request.genre(),
				request.minPlayers(), request.maxPlayers(), request.releaseYear()));
	}

	@Transactional
	public Game update(Long id, GameRequest request) {
		checkRange(request.minPlayers(), request.maxPlayers());
		Game game = find(id);
		if (parties.countOutsideRange(id, request.minPlayers(), request.maxPlayers()) > 0) {
			throw new ConflictException("game " + id + " has a party outside the new range");
		}
		game.update(request.name(), request.genre(), request.minPlayers(),
				request.maxPlayers(), request.releaseYear());
		return game;
	}

	public void delete(Long id) {
		if (!games.existsById(id)) {
			throw new NotFoundException("game " + id + " not found");
		}
		try {
			games.deleteById(id);
			games.flush();
		} catch (DataIntegrityViolationException e) {
			throw new ConflictException("game " + id + " has parties");
		}
	}

	private void checkRange(int minPlayers, int maxPlayers) {
		if (maxPlayers < minPlayers) {
			throw new IllegalArgumentException("maxPlayers must be at least minPlayers");
		}
	}
}
