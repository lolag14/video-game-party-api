package dongseo.video_game_party_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

// Needs the database from reset.sql. Each test is rolled back, so the starting data stays as it was.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiFailureTest {

	@Autowired
	private MockMvc mvc;

	// Class passwords are the name + 1234.
	private static String basic(String username) {
		String pair = username + ":" + username + "1234";
		return "Basic " + Base64.getEncoder()
				.encodeToString(pair.getBytes(StandardCharsets.UTF_8));
	}

	private static String startIn(int days) {
		return LocalDateTime.now().plusDays(days).withNano(0).toString();
	}

	private static String partyJson(String name, String startTime, int partySize) {
		return """
				{ "name": "%s", "startTime": "%s", "partySize": %d }
				""".formatted(name, startTime, partySize);
	}

	@Test
	void deleteWithoutLoginIs401() throws Exception {
		mvc.perform(delete("/api/games/1"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("login required"));
	}

	@Test
	void plainUserCannotCreateAGame() throws Exception {
		mvc.perform(post("/api/games")
				.header("Authorization", basic("mina"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Test Game", "genre": "co-op", "minPlayers": 1, "maxPlayers": 4,
						  "releaseYear": 2020 }
						"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("admin role required"));
	}

	@Test
	void adminCreatesAGame() throws Exception {
		mvc.perform(post("/api/games")
				.header("Authorization", basic("admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Test Game", "genre": "co-op", "minPlayers": 1, "maxPlayers": 4,
						  "releaseYear": 2020 }
						"""))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"));
	}

	@Test
	void aPlainUserCannotReplaceAGame() throws Exception {
		mvc.perform(put("/api/games/4")
				.header("Authorization", basic("mina"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Rocket League", "genre": "sports", "minPlayers": 2, "maxPlayers": 5,
						  "releaseYear": 2015 }
						"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("admin role required"));
	}

	@Test
	void adminReplacesAGame() throws Exception {
		mvc.perform(put("/api/games/4")
				.header("Authorization", basic("admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Rocket League Updated", "genre": "sports", "minPlayers": 2,
						  "maxPlayers": 5, "releaseYear": 2015 }
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Rocket League Updated"));
	}

	@Test
	void replacingAMissingGameIs404() throws Exception {
		mvc.perform(put("/api/games/99")
				.header("Authorization", basic("admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Missing", "genre": "party", "minPlayers": 2, "maxPlayers": 4,
						  "releaseYear": 2020 }
						"""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("game 99 not found"));
	}

	@Test
	void aPlainUserCannotDeleteAGame() throws Exception {
		mvc.perform(delete("/api/games/1").header("Authorization", basic("mina")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("admin role required"));
	}

	@Test
	void adminDeletesAGameWithoutParties() throws Exception {
		MvcResult createResult = mvc.perform(post("/api/games")
				.header("Authorization", basic("admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Temporary game", "genre": "party", "minPlayers": 1,
						  "maxPlayers": 4, "releaseYear": 2020 }
						"""))
				.andExpect(status().isCreated())
				.andReturn();
		String location = createResult.getResponse().getHeader("Location");
		assertNotNull(location);

		mvc.perform(delete(location).header("Authorization", basic("admin")))
				.andExpect(status().isNoContent());
	}

	@Test
	void deletingAMissingGameIs404() throws Exception {
		mvc.perform(delete("/api/games/99").header("Authorization", basic("admin")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("game 99 not found"));
	}

	@Test
	void wrongPasswordIs401() throws Exception {
		String wrong = "Basic " + Base64.getEncoder()
				.encodeToString("mina:wrongpass".getBytes(StandardCharsets.UTF_8));

		mvc.perform(get("/api/parties/1").header("Authorization", wrong))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("wrong username or password"));
	}

	@Test
	void madeUpTokenIs401() throws Exception {
		mvc.perform(get("/api/parties/1").header("Authorization", "Bearer not-a-token"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("token is invalid or expired"));
	}

	@Test
	void loginReturnsAToken() throws Exception {
		mvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "username": "mina", "password": "mina1234" }
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer"));
	}

	@Test
	void loginWithWrongPasswordIs401() throws Exception {
		mvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "username": "mina", "password": "wrongpass" }
						"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("wrong username or password"));
	}

	@Test
	void loginWithInvalidFieldsIs400() throws Exception {
		mvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "username": "mina", "password": "" }
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("request has invalid fields"));
	}

	@Test
	void signupCreatesAUserAccount() throws Exception {
		mvc.perform(post("/api/auth/signup")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "username": "newplayer1", "password": "securepass123" }
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.username").value("newplayer1"))
				.andExpect(jsonPath("$.role").value("USER"))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	@Test
	void signupWithInvalidFieldsIs400() throws Exception {
		mvc.perform(post("/api/auth/signup")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "username": "BAD", "password": "short" }
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("request has invalid fields"))
				.andExpect(jsonPath("$.fieldErrors.length()").value(2));
	}

	@Test
	void signupWithATakenNameIs409() throws Exception {
		mvc.perform(post("/api/auth/signup")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "username": "mina", "password": "whatever123" }
						"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("username mina is taken"));
	}

	@Test
	void anotherUsersPartyIs403() throws Exception {
		mvc.perform(get("/api/parties/1").header("Authorization", basic("omar")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("party 1 belongs to another user"));
	}

	@Test
	void partyOwnerMayReadTheirParty() throws Exception {
		mvc.perform(get("/api/parties/1").header("Authorization", basic("mina")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.owner").value("mina"));
	}

	@Test
	void partyDetailsRequireLogin() throws Exception {
		mvc.perform(get("/api/parties/1"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("login required"));
	}

	@Test
	void creatingAPartyRequiresLogin() throws Exception {
		mvc.perform(post("/api/games/4/parties")
				.contentType(MediaType.APPLICATION_JSON)
				.content(partyJson("Anonymous party", startIn(3), 3)))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("login required"));
	}

	@Test
	void updatingAPartyRequiresLogin() throws Exception {
		mvc.perform(put("/api/parties/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(partyJson("Anonymous update", startIn(3), 3)))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("login required"));
	}

	@Test
	void cancellingAPartyRequiresLogin() throws Exception {
		mvc.perform(delete("/api/parties/1"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("login required"));
	}

	@Test
	void anAdminMayReadAnyParty() throws Exception {
		mvc.perform(get("/api/parties/1").header("Authorization", basic("admin")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.owner").value("mina"));
	}

	@Test
	void anAdminMayNotEditAParty() throws Exception {
		mvc.perform(put("/api/parties/1")
				.header("Authorization", basic("admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(partyJson("Admin edit", startIn(3), 3)))
				.andExpect(status().isForbidden());
	}

	@Test
	void partyOwnerMayUpdateTheirParty() throws Exception {
		mvc.perform(put("/api/parties/1")
				.header("Authorization", basic("mina"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(partyJson("Updated by owner", startIn(3), 3)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Updated by owner"));
	}

	@Test
	void anotherUserMayNotUpdateAParty() throws Exception {
		mvc.perform(put("/api/parties/1")
				.header("Authorization", basic("omar"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(partyJson("Updated by another user", startIn(3), 3)))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("party 1 belongs to another user"));
	}

	@Test
	void partyOwnerMayCancelTheirParty() throws Exception {
		mvc.perform(delete("/api/parties/1").header("Authorization", basic("mina")))
				.andExpect(status().isNoContent());
	}

	@Test
	void adminMayCancelAnotherUsersParty() throws Exception {
		mvc.perform(delete("/api/parties/1").header("Authorization", basic("admin")))
				.andExpect(status().isNoContent());
	}

	@Test
	void anotherUserMayNotCancelAParty() throws Exception {
		mvc.perform(delete("/api/parties/1").header("Authorization", basic("omar")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("party 1 belongs to another user"));
	}

	@Test
	void missingPartyIs404() throws Exception {
		mvc.perform(get("/api/parties/99").header("Authorization", basic("omar")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("party 99 not found"));
	}

	@Test
	void partiesOfAGameArePublic() throws Exception {
		mvc.perform(get("/api/games/4/parties"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void partiesMineRequiresLogin() throws Exception {
		mvc.perform(get("/api/parties/mine"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("login required"));
	}

	@Test
	void partyListContainsOnlyTheLoggedInUsersParties() throws Exception {
		mvc.perform(get("/api/parties/mine").header("Authorization", basic("mina")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(3))
				.andExpect(jsonPath("$[0].owner").value("mina"))
				.andExpect(jsonPath("$[1].owner").value("mina"))
				.andExpect(jsonPath("$[2].owner").value("mina"));
	}

	@Test
	void deletingAGameWithPartiesIs409() throws Exception {
		mvc.perform(delete("/api/games/4").header("Authorization", basic("admin")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("game 4 has parties"));
	}

	@Test
	void shrinkingTheRangeBelowAPartyIs409() throws Exception {
		mvc.perform(put("/api/games/3")
				.header("Authorization", basic("admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Among Us", "genre": "party", "minPlayers": 4, "maxPlayers": 5,
						  "releaseYear": 2018 }
						"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message")
						.value("game 3 has a party outside the new range"));
	}

	@Test
	void maxPlayersBelowMinPlayersIs400() throws Exception {
		mvc.perform(post("/api/games")
				.header("Authorization", basic("admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Broken", "genre": "co-op", "minPlayers": 4, "maxPlayers": 2,
						  "releaseYear": 2020 }
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("maxPlayers must be at least minPlayers"));
	}

	@Test
	void replacementWithMaxPlayersBelowMinPlayersIs400() throws Exception {
		mvc.perform(put("/api/games/4")
				.header("Authorization", basic("admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Rocket League", "genre": "sports", "minPlayers": 5,
						  "maxPlayers": 2, "releaseYear": 2015 }
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("maxPlayers must be at least minPlayers"));
	}

	@Test
	void playersFilterKeepsGamesThatFit() throws Exception {
		mvc.perform(get("/api/games").param("players", "4"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(3));
	}

	@Test
	void playersFilterRejectsZeroAndText() throws Exception {
		mvc.perform(get("/api/games").param("players", "0"))
				.andExpect(status().isBadRequest());
		mvc.perform(get("/api/games").param("players", "abc"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void missingGameIs404() throws Exception {
		mvc.perform(get("/api/games/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("game 99 not found"));
	}

	@Test
	void gameListIsPublic() throws Exception {
		mvc.perform(get("/api/games"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(4));
	}

	@Test
	void findingAGameIsPublic() throws Exception {
		mvc.perform(get("/api/games/4"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Rocket League"))
				.andExpect(jsonPath("$.maxPlayers").value(4));
	}

	@Test
	void listForAMissingGameIs404() throws Exception {
		mvc.perform(get("/api/games/99/parties"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("game 99 not found"));
	}

	@Test
	void loggedInUserCanCreateAPartyAsOwner() throws Exception {
		mvc.perform(post("/api/games/4/parties")
				.header("Authorization", basic("omar"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(partyJson("HTTP owner test", startIn(20), 3)))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.owner").value("omar"))
				.andExpect(jsonPath("$.name").value("HTTP owner test"));
	}
}
