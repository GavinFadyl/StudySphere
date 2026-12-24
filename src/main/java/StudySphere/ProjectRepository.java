
package StudySphere;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Find all projects created by a particular student
    List<Project> findByCreatorId(Long studentId);

    // Find projects by category
    List<Project> findByCategoryIgnoreCase(String category);

    // Find projects by university
    List<Project> findByUniversityIgnoreCase(String university);

    // Find projects by status
    List<Project> findByStatusIgnoreCase(String status);

    // Search projects by title
    List<Project> findByTitleContainingIgnoreCase(String title);

}
