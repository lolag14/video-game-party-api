package dongseo.video_game_party_api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Parties", description = "Parties planned for a game")
@RestController
@RequestMapping("/api")
public class PartyController {

	private final PartyService partyService;

	public PartyController(PartyService partyService) {
		this.partyService = partyService;
	}

	@Operation(summary = "Lists the parties of a game, earliest first")
	@ApiResponse(responseCode = "200", description = "Parties listed")
	@ApiResponse(responseCode = "404", description = "Game not found")
	@GetMapping("/games/{gameId}/parties")
	public List<PartyResponse> listForGame(@PathVariable Long gameId) {
		return partyService.findByGame(gameId).stream()
				.map(PartyResponse::from)
				.toList();
	}

	@Operation(summary = "Creates a party for a game; the owner is the logged-in user")
	@ApiResponse(responseCode = "201", description = "Party created, location header points to it")
	@ApiResponse(responseCode = "400",
			description = "Invalid fields, start not within 30 days, or size outside the game's range")
	@ApiResponse(responseCode = "401", description = "Login required")
	@ApiResponse(responseCode = "404", description = "Game not found")
	@ApiResponse(responseCode = "409", description = "You already have a party for this game at that time")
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

	@Operation(summary = "Lists the logged-in user's parties, earliest first")
	@ApiResponse(responseCode = "200", description = "User's parties listed")
	@ApiResponse(responseCode = "401", description = "Login required")
	@GetMapping("/parties/mine")
	public List<PartyResponse> listMine(Authentication authentication) {
		return partyService.findMine(authentication.getName()).stream()
				.map(PartyResponse::from)
				.toList();
	}

	@Operation(summary = "Finds a party; only its owner or an admin may read it")
	@ApiResponse(responseCode = "200", description = "Party found")
	@ApiResponse(responseCode = "403", description = "Party belongs to another user")
	@ApiResponse(responseCode = "404", description = "Party not found")
	@GetMapping("/parties/{id}")
	public PartyResponse findOne(@PathVariable Long id, Authentication authentication) {
		return PartyResponse.from(
				partyService.get(id, authentication.getName(), hasAdminRole(authentication)));
	}

	private static boolean hasAdminRole(Authentication authentication) {
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
	}

	@Operation(summary = "Cancels a party; its owner or an admin may do it")
	@ApiResponse(responseCode = "204", description = "Party cancelled")
	@ApiResponse(responseCode = "403", description = "Party belongs to another user")
	@ApiResponse(responseCode = "404", description = "Party not found")
	@DeleteMapping("/parties/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void remove(@PathVariable Long id, Authentication authentication) {
		partyService.delete(id, authentication.getName(), hasAdminRole(authentication));
	}

	@Operation(summary = "Edits a party; only its owner may do it")
	@ApiResponse(responseCode = "200", description = "Party updated")
	@ApiResponse(responseCode = "400", description = "Invalid fields, rule B")
	@ApiResponse(responseCode = "403", description = "Party belongs to another user")
	@ApiResponse(responseCode = "404", description = "Party not found")
	@ApiResponse(responseCode = "409", description = "Rule A: another party of yours at that time")
	@PutMapping("/parties/{id}")
	public PartyResponse update(@PathVariable Long id,
			@Valid @RequestBody PartyRequest request,
			Authentication authentication) {
		return PartyResponse.from(partyService.update(id, authentication.getName(),
				request.name(), request.startTime(), request.partySize()));
	}
}
