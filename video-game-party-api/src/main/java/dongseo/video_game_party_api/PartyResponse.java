package dongseo.video_game_party_api;

import java.time.LocalDateTime;

public record PartyResponse(Long id, Long gameId, String gameName, String owner,
		LocalDateTime createdAt, String name, LocalDateTime startTime, int partySize) {

	public static PartyResponse from(Party party) {
		return new PartyResponse(
				party.getId(),
				party.getGame().getId(),
				party.getGame().getName(),
				party.getOwner().getUsername(),
				party.getCreatedAt(),
				party.getName(),
				party.getStartTime(),
				party.getPartySize());
	}
}
