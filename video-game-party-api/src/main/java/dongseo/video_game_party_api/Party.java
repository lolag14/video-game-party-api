package dongseo.video_game_party_api;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class Party {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "game_id")
	private Game game;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "owner_id")
	private AppUser owner;

	private LocalDateTime createdAt;
	private String name;
	private LocalDateTime startTime;
	private int partySize;

	protected Party() {
	}

	public Party(Game game, AppUser owner, LocalDateTime createdAt, String name,
			LocalDateTime startTime, int partySize) {
		this.game = game;
		this.owner = owner;
		this.createdAt = createdAt;
		this.name = name;
		this.startTime = startTime;
		this.partySize = partySize;
	}

	public Long getId() {
		return id;
	}

	public Game getGame() {
		return game;
	}

	public AppUser getOwner() {
		return owner;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public String getName() {
		return name;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public int getPartySize() {
		return partySize;
	}

	public boolean isOwnedBy(String username) {
		return owner.getUsername().equals(username);
	}

	public void update(String name, LocalDateTime startTime, int partySize) {
		this.name = name;
		this.startTime = startTime;
		this.partySize = partySize;
	}
}
