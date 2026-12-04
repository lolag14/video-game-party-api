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

	public List<Party> findMine(String username) {
		return parties.findMine(username);
	}

	@Transactional
	public Party create(Long gameId, String username, String name,
			LocalDateTime startTime, int partySize) {
		Game game = games.findById(gameId)
				.orElseThrow(() -> new NotFoundException("game " + gameId + " not found"));
		checkRuleB(game, startTime, partySize);
		if (parties.existsByOwnerUsernameAndGameIdAndStartTime(username, gameId, startTime)) {
			throw slotTaken(gameId);
		}
		AppUser owner = users.findByUsername(username)
				.orElseThrow(() -> new NotFoundException("user " + username + " not found"));
		return parties.save(new Party(game, owner, LocalDateTime.now(clock),
				name, startTime, partySize));
	}

	private void checkRuleB(Game game, LocalDateTime startTime, int partySize) {
		LocalDateTime now = LocalDateTime.now(clock);
		if (startTime.isBefore(now) || startTime.isAfter(now.plusDays(30))) {
			throw new IllegalArgumentException("startTime must be within the next 30 days");
		}
		if (partySize < game.getMinPlayers() || partySize > game.getMaxPlayers()) {
			throw new IllegalArgumentException("partySize " + partySize + " must be between "
					+ game.getMinPlayers() + " and " + game.getMaxPlayers()
					+ " for game " + game.getId());
		}
	}

	private ConflictException slotTaken(Long gameId) {
		return new ConflictException(
				"you already have a party for game " + gameId + " at that time");
	}
}
