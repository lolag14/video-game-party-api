package dongseo.video_game_party_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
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
	void wrongPasswordIs401() throws Exception {
		String wrong = "Basic " + Base64.getEncoder()
				.encodeToString("mina:wrongpass".getBytes(StandardCharsets.UTF_8));

		mvc.perform(get("/api/auth/me").header("Authorization", wrong))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("wrong username or password"));
	}

	@Test
	void madeUpTokenIs401() throws Exception {
		mvc.perform(get("/api/auth/me").header("Authorization", "Bearer not-a-token"))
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
	void signupWithATakenNameIs409() throws Exception {
		mvc.perform(post("/api/auth/signup")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "username": "mina", "password": "whatever123" }
						"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("username mina is taken"));
	}
}
