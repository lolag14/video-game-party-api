package dongseo.video_game_party_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;

class GameServiceTest {

	private GameRepository games;
	private PartyRepository parties;
	private GameService service;
	private final Game amongUs = new Game(3L, "Among Us", "party", 4, 10, 2018);

	@BeforeEach
	void setUp() {
		games = mock(GameRepository.class);
		parties = mock(PartyRepository.class);
		service = new GameService(games, parties);
	}

	@Test
	void listReturnsEveryGameSortedById() {
		when(games.findAll(any(Sort.class))).thenReturn(List.of(amongUs));

		assertEquals(List.of(amongUs), service.list(null));
		verify(games).findAll(Sort.by("id"));
		verify(games, never()).findByPlayers(anyInt());
	}

	@Test
	void listWithPlayersUsesTheRangeQuery() {
		when(games.findByPlayers(6)).thenReturn(List.of(amongUs));

		assertEquals(List.of(amongUs), service.list(6));
		verify(games).findByPlayers(6);
		verify(games, never()).findAll(any(Sort.class));
	}

	@Test
	void listRefusesPlayersBelowOne() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> service.list(0));
		assertEquals("players must be a whole number of at least 1", exception.getMessage());

		assertThrows(IllegalArgumentException.class, () -> service.list(-3));
	}

	@Test
	void findReturnsTheGame() {
		when(games.findById(3L)).thenReturn(Optional.of(amongUs));

		assertSame(amongUs, service.find(3L));
	}

	@Test
	void findRefusesAMissingGame() {
		when(games.findById(99L)).thenReturn(Optional.empty());

		NotFoundException exception = assertThrows(NotFoundException.class,
				() -> service.find(99L));

		assertEquals("game 99 not found", exception.getMessage());
	}

	@Test
	void createSavesTheGame() {
		when(games.save(any(Game.class))).thenAnswer(call -> call.getArgument(0));

		Game saved = service.create(new GameRequest("Mario Kart 8", "racing", 1, 4, 2014));

		assertEquals("Mario Kart 8", saved.getName());
		assertEquals(4, saved.getMaxPlayers());
	}

	@Test
	void createRefusesMaxPlayersBelowMinPlayers() {
		GameRequest broken = new GameRequest("Broken", "co-op", 4, 2, 2020);

		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> service.create(broken));

		assertEquals("maxPlayers must be at least minPlayers", exception.getMessage());
		verify(games, never()).save(any(Game.class));
	}

	@Test
	void updateChangesTheGameWithoutSave() {
		when(games.findById(3L)).thenReturn(Optional.of(amongUs));

		Game updated = service.update(3L, new GameRequest("Among Us VR", "party", 4, 12, 2022));

		assertSame(amongUs, updated);
		assertEquals("Among Us VR", amongUs.getName());
		assertEquals(12, amongUs.getMaxPlayers());
		verify(games, never()).save(any(Game.class));
	}

	@Test
	void updateRefusesWhenAPartyWouldFallOutside() {
		when(games.findById(3L)).thenReturn(Optional.of(amongUs));
		when(parties.countOutsideRange(3L, 4, 5)).thenReturn(2L);

		ConflictException exception = assertThrows(ConflictException.class,
				() -> service.update(3L, new GameRequest("Among Us", "party", 4, 5, 2018)));

		assertEquals("game 3 has a party outside the new range", exception.getMessage());
		assertEquals(10, amongUs.getMaxPlayers());
	}

	@Test
	void updateChecksTheRangeBeforeLookingUpTheGame() {
		GameRequest broken = new GameRequest("X", "party", 5, 2, 2018);

		assertThrows(IllegalArgumentException.class, () -> service.update(99L, broken));
		verify(games, never()).findById(any());
	}

	@Test
	void deleteRemovesAnExistingGame() {
		when(games.existsById(3L)).thenReturn(true);

		service.delete(3L);

		verify(games).deleteById(3L);
	}

	@Test
	void deleteRefusesAMissingGame() {
		when(games.existsById(99L)).thenReturn(false);

		assertThrows(NotFoundException.class, () -> service.delete(99L));
		verify(games, never()).deleteById(any());
	}

	@Test
	void deleteTurnsAForeignKeyErrorIntoConflict() {
		when(games.existsById(4L)).thenReturn(true);
		doThrow(new DataIntegrityViolationException("fk")).when(games).deleteById(4L);

		ConflictException exception = assertThrows(ConflictException.class,
				() -> service.delete(4L));

		assertEquals("game 4 has parties", exception.getMessage());
	}
}
