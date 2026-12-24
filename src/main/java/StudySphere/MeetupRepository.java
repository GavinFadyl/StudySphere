
package StudySphere;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MeetupRepository extends JpaRepository<Meetup, Long> {

    List<Meetup> findByCategoryIgnoreCase(String category);

    List<Meetup> findByUniversityIgnoreCase(String university);

    List<Meetup> findByFormatIgnoreCase(String format);

    List<Meetup> findByStatusIgnoreCase(String status);

    List<Meetup> findByTitleContainingIgnoreCase(String title);

    List<Meetup> findByCreatorId(Long studentId);
}
