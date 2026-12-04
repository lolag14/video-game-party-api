package dongseo.video_game_party_api;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PartyService {

	private final GameRepository games;
	private final PartyRepository parties;
	private final AppUserRepository users;
	private final Clock clock;

	public PartyService(GameRepository games, PartyRepository parties,
			AppUserRepository users, Clock clock) {
		this.games = games;
		this.parties = parties;
		this.users = users;
		this.clock = clock;
	}

	public List<Party> findByGame(Long gameId) {
		if (!games.existsById(gameId)) {
			throw new NotFoundException("game " + gameId + " not found");
		}
		return parties.findByGame(gameId);
	}

	@Transactional
	public Party create(Long gameId, String username, String name,
			LocalDateTime startTime, int partySize) {
		Game game = games.findById(gameId)
				.orElseThrow(() -> new NotFoundException("game " + gameId + " not found"));
		AppUser owner = users.findByUsername(username)
				.orElseThrow(() -> new NotFoundException("user " + username + " not found"));
		return parties.save(new Party(game, owner, LocalDateTime.now(clock),
				name, startTime, partySize));
	}
}
