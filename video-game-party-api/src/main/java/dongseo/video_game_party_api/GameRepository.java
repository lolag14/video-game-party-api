package dongseo.video_game_party_api;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GameRepository extends JpaRepository<Game, Long> {

	@Query("""
			select g from Game g
			where g.minPlayers <= :players
			and g.maxPlayers >= :players
			order by g.id
			""")
	List<Game> findByPlayers(@Param("players") int players);
}
