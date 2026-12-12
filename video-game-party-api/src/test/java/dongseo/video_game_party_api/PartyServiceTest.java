package dongseo.video_game_party_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PartyServiceTest {

	private GameRepository games;
	private PartyRepository parties;
	private AppUserRepository users;
	private PartyService service;
	private final Clock clock = Clock.fixed(Instant.parse("2026-12-01T00:00:00Z"), ZoneOffset.UTC);
	private final LocalDateTime now = LocalDateTime.now(clock);
	private final LocalDateTime soon = now.plusDays(3).withHour(20);
	private final Game rocketLeague = new Game(4L, "Rocket League", "sports", 2, 4, 2015);
	private final AppUser mina = new AppUser("mina", "hash", "USER");

	@BeforeEach
	void setUp() {
		games = mock(GameRepository.class);
		parties = mock(PartyRepository.class);
		users = mock(AppUserRepository.class);
		service = new PartyService(games, parties, users, clock);
		when(games.findById(4L)).thenReturn(Optional.of(rocketLeague));
		when(users.findByUsername("mina")).thenReturn(Optional.of(mina));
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

	@Test
	void findMineReturnsTheUsersParties() {
		Party ranked = new Party(rocketLeague, mina, now, "Ranked grind", soon, 3);
		when(parties.findByOwnerUsername("mina")).thenReturn(List.of(ranked));

		assertEquals(List.of(ranked), service.findMine("mina"));
	}

	@Test
	void createRefusesAMissingGame() {
		when(games.findById(99L)).thenReturn(Optional.empty());

		assertThrows(NotFoundException.class,
				() -> service.create(99L, "mina", "Ranked", soon, 3));
	}

	@Test
	void createSavesWithTheLoggedInOwner() {
		when(parties.save(any())).thenAnswer(call -> call.getArgument(0));

		Party saved = service.create(4L, "mina", "Ranked", soon, 3);

		assertSame(mina, saved.getOwner());
		assertSame(rocketLeague, saved.getGame());
		assertEquals(now, saved.getCreatedAt());
	}

	@Test
	void createRefusesAStartInThePast() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> service.create(4L, "mina", "Ranked", now.minusDays(1), 3));

		assertEquals("startTime must be within the next 30 days", exception.getMessage());
		verify(parties, never()).save(any());
	}

	@Test
	void createRefusesAStartMoreThan30DaysAway() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> service.create(4L, "mina", "Ranked", now.plusDays(31), 3));

		assertEquals("startTime must be within the next 30 days", exception.getMessage());
		verify(parties, never()).save(any());
	}

	@Test
	void createAcceptsExactly30DaysAway() {
		when(parties.save(any())).thenAnswer(call -> call.getArgument(0));

		Party saved = service.create(4L, "mina", "Ranked", now.plusDays(30), 3);

		assertEquals(now.plusDays(30), saved.getStartTime());
	}

	@Test
	void createRefusesASizeAboveTheRange() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> service.create(4L, "mina", "Ranked", soon, 6));

		assertEquals("partySize 6 must be between 2 and 4 for game 4", exception.getMessage());
		verify(parties, never()).save(any());
	}

	@Test
	void createRefusesASizeBelowTheRange() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> service.create(4L, "mina", "Ranked", soon, 1));

		assertEquals("partySize 1 must be between 2 and 4 for game 4", exception.getMessage());
		verify(parties, never()).save(any());
	}

	@Test
	void createRefusesTheSameSlot() {
		when(parties.existsByOwnerUsernameAndGameIdAndStartTime("mina", 4L, soon))
				.thenReturn(true);

		ConflictException exception = assertThrows(ConflictException.class,
				() -> service.create(4L, "mina", "Ranked", soon, 3));

		assertEquals("you already have a party for game 4 at that time", exception.getMessage());
		verify(parties, never()).save(any());
	}

	@Test
	void ruleBIsCheckedBeforeRuleA() {
		when(parties.existsByOwnerUsernameAndGameIdAndStartTime(eq("mina"), eq(4L), any()))
				.thenReturn(true);

		assertThrows(IllegalArgumentException.class,
				() -> service.create(4L, "mina", "Ranked", soon, 6));

		verify(parties, never()).existsByOwnerUsernameAndGameIdAndStartTime(any(), any(), any());
	}

	@Test
	void getRefusesAnotherUserButAllowsTheOwnerAndAnAdmin() {
		Party minasParty = new Party(rocketLeague, mina, now, "Ranked", soon, 3);
		when(parties.findById(1L)).thenReturn(Optional.of(minasParty));

		assertThrows(ForbiddenException.class, () -> service.get(1L, "omar", false));
		assertSame(minasParty, service.get(1L, "mina", false));
		assertSame(minasParty, service.get(1L, "admin", true));
	}

	@Test
	void getRefusesAMissingParty() {
		when(parties.findById(99L)).thenReturn(Optional.empty());

		assertThrows(NotFoundException.class, () -> service.get(99L, "mina", false));
	}

	@Test
	void deleteRefusesAnotherUser() {
		Party minasParty = new Party(rocketLeague, mina, now, "Ranked", soon, 3);
		when(parties.findById(1L)).thenReturn(Optional.of(minasParty));

		assertThrows(ForbiddenException.class, () -> service.delete(1L, "omar", false));
		verify(parties, never()).delete(any(Party.class));
	}

	@Test
	void ownerAndAdminMayDelete() {
		Party minasParty = new Party(rocketLeague, mina, now, "Ranked", soon, 3);
		when(parties.findById(1L)).thenReturn(Optional.of(minasParty));

		service.delete(1L, "mina", false);
		service.delete(1L, "admin", true);

		verify(parties, times(2)).delete(minasParty);
	}

	@Test
	void updateRefusesAnotherUserEvenAnAdmin() {
		Party minasParty = new Party(rocketLeague, mina, now, "Ranked", soon, 3);
		when(parties.findById(1L)).thenReturn(Optional.of(minasParty));

		assertThrows(ForbiddenException.class,
				() -> service.update(1L, "omar", "Mine now", soon, 3));
		assertThrows(ForbiddenException.class,
				() -> service.update(1L, "admin", "Admin edit", soon, 3));
	}

	@Test
	void updateChecksRuleBAgain() {
		Party old = new Party(rocketLeague, mina, now.minusDays(10),
				"Old", now.minusDays(2), 3);
		when(parties.findById(1L)).thenReturn(Optional.of(old));

		assertThrows(IllegalArgumentException.class,
				() -> service.update(1L, "mina", "Renamed", old.getStartTime(), 3));
	}

	@Test
	void updateIgnoresThePartyItself() {
		Party minasParty = new Party(rocketLeague, mina, now, "Ranked", soon, 3);
		when(parties.findById(1L)).thenReturn(Optional.of(minasParty));
		when(parties.existsByOwnerUsernameAndGameIdAndStartTimeAndIdNot(
				"mina", 4L, soon, 1L)).thenReturn(false);

		Party updated = service.update(1L, "mina", "Renamed", soon, 4);

		assertEquals("Renamed", updated.getName());
		assertEquals(4, updated.getPartySize());
		verify(parties, never()).save(any());
	}

	@Test
	void updateRefusesASlotTakenByAnotherOfMyParties() {
		Party minasParty = new Party(rocketLeague, mina, now, "Ranked", soon, 3);
		when(parties.findById(1L)).thenReturn(Optional.of(minasParty));
		when(parties.existsByOwnerUsernameAndGameIdAndStartTimeAndIdNot(
				"mina", 4L, soon, 1L)).thenReturn(true);

		assertThrows(ConflictException.class,
				() -> service.update(1L, "mina", "Renamed", soon, 3));
	}
}
