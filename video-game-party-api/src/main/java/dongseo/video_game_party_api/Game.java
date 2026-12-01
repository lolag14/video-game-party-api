package dongseo.video_game_party_api;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Game {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private String genre;
	private int minPlayers;
	private int maxPlayers;
	private int releaseYear;

	protected Game() {
	}

	public Game(Long id, String name, String genre, int minPlayers, int maxPlayers, int releaseYear) {
		this.id = id;
		this.name = name;
		this.genre = genre;
		this.minPlayers = minPlayers;
		this.maxPlayers = maxPlayers;
		this.releaseYear = releaseYear;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getGenre() {
		return genre;
	}

	public int getMinPlayers() {
		return minPlayers;
	}

	public int getMaxPlayers() {
		return maxPlayers;
	}

	public int getReleaseYear() {
		return releaseYear;
	}

	public void update(String name, String genre, int minPlayers, int maxPlayers, int releaseYear) {
		this.name = name;
		this.genre = genre;
		this.minPlayers = minPlayers;
		this.maxPlayers = maxPlayers;
		this.releaseYear = releaseYear;
	}
}
