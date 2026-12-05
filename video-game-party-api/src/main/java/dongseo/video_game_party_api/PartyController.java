package dongseo.video_game_party_api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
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

	@PostMapping("/games/{gameId}/parties")
	public ResponseEntity<PartyResponse> create(@PathVariable Long gameId,
			@Valid @RequestBody PartyRequest request,
			Authentication authentication) {
		Party party = partyService.create(gameId, authentication.getName(),
				request.name(), request.startTime(), request.partySize());
		return ResponseEntity
				.created(URI.create("/api/parties/" + party.getId()))
				.body(PartyResponse.from(party));
	}

	@GetMapping("/parties/mine")
	public List<PartyResponse> mine(Authentication authentication) {
		return partyService.findMine(authentication.getName()).stream()
				.map(PartyResponse::from)
				.toList();
	}

	@GetMapping("/parties/{id}")
	public PartyResponse findOne(@PathVariable Long id, Authentication authentication) {
		return PartyResponse.from(
				partyService.get(id, authentication.getName(), hasAdminRole(authentication)));
	}

	private static boolean hasAdminRole(Authentication authentication) {
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
	}

	@DeleteMapping("/parties/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void remove(@PathVariable Long id, Authentication authentication) {
		partyService.delete(id, authentication.getName(), hasAdminRole(authentication));
	}

	@PutMapping("/parties/{id}")
	public PartyResponse update(@PathVariable Long id,
			@Valid @RequestBody PartyRequest request,
			Authentication authentication) {
		return PartyResponse.from(partyService.update(id, authentication.getName(),
				request.name(), request.startTime(), request.partySize()));
	}
}
