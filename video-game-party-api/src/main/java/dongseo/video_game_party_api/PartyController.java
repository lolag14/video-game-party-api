package dongseo.video_game_party_api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PartyController {

	private final PartyService partyService;

	public PartyController(PartyService partyService) {
		this.partyService = partyService;
	}

	@GetMapping("/games/{gameId}/parties")
	public List<PartyResponse> listForGame(@PathVariable Long gameId) {
		return partyService.findByGame(gameId).stream()
				.map(PartyResponse::from)
				.toList();
	}
}
