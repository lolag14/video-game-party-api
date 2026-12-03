package dongseo.video_game_party_api;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PartyService {

	private final GameRepository games;
	private final PartyRepository parties;

	public PartyService(GameRepository games, PartyRepository parties) {
		this.games = games;
		this.parties = parties;
	}

	public List<Party> findByGame(Long gameId) {
		if (!games.existsById(gameId)) {
			throw new NotFoundException("game " + gameId + " not found");
		}
		return parties.findByGame(gameId);
	}
}
