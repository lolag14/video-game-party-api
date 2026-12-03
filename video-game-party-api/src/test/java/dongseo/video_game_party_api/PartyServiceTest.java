package dongseo.video_game_party_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PartyServiceTest {

	private GameRepository games;
	private PartyRepository parties;
	private PartyService service;
	private final Game rocketLeague = new Game(4L, "Rocket League", "sports", 2, 4, 2015);
	private final AppUser mina = new AppUser("mina", "hash", "USER");

	@BeforeEach
	void setUp() {
		games = mock(GameRepository.class);
		parties = mock(PartyRepository.class);
		service = new PartyService(games, parties);
	}

	@Test
	void findByGameReturnsTheParties() {
		Party ranked = new Party(rocketLeague, mina, LocalDateTime.of(2026, 12, 1, 0, 0),
				"Ranked grind", LocalDateTime.of(2026, 12, 4, 20, 0), 3);
		when(games.existsById(4L)).thenReturn(true);
		when(parties.findByGame(4L)).thenReturn(List.of(ranked));

		assertEquals(List.of(ranked), service.findByGame(4L));
	}

	@Test
	void findByGameRefusesAMissingGame() {
		when(games.existsById(99L)).thenReturn(false);

		assertThrows(NotFoundException.class, () -> service.findByGame(99L));
		verify(parties, never()).findByGame(any());
	}
}
