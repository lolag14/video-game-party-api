package dongseo.video_game_party_api;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PartyRepository extends JpaRepository<Party, Long> {

	@Query("""
			select p from Party p
			join fetch p.game
			join fetch p.owner
			where p.game.id = :gameId
			order by p.startTime
			""")
	List<Party> findByGameId(@Param("gameId") Long gameId);
}
