package dongseo.video_game_party_api;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PartyRepository extends JpaRepository<Party, Long> {

	@Query("""
			select p from Party p
			join fetch p.game
			join fetch p.owner
			where p.game.id = :gameId
			order by p.startTime
			""")
	List<Party> findByGame(@Param("gameId") Long gameId);

	boolean existsByOwnerUsernameAndGameIdAndStartTime(
			String username, Long gameId, LocalDateTime startTime);

	@Query("""
			select p from Party p
			join fetch p.game
			join fetch p.owner
			where p.owner.username = :username
			order by p.startTime
			""")
	List<Party> findByOwnerUsername(@Param("username") String username);

	boolean existsByOwnerUsernameAndGameIdAndStartTimeAndIdNot(
			String username, Long gameId, LocalDateTime startTime, Long id);

	@Query("""
			select count(p) from Party p
			where p.game.id = :gameId
			and (p.partySize < :min or p.partySize > :max)
			""")
	long countOutsideRange(@Param("gameId") Long gameId,
			@Param("min") int min,
			@Param("max") int max);
}
