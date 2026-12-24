
package StudySphere;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    // Create a new project
    @Transactional
    public Project createProject(Project project, Student creator) {

        if (creator == null) {
            throw new IllegalArgumentException(
                    "A student account is required to create a project."
            );
        }

        project.setCreator(creator);

        project.setStatus("Recruiting");

        return projectRepository.save(project);
    }

    // Retrieve all projects
    @Transactional(readOnly = true)
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    // Retrieve projects created by a student
    @Transactional(readOnly = true)
    public List<Project> getProjectsByStudent(Long studentId) {
        return projectRepository.findByCreatorId(studentId);
    }

    // Retrieve projects by category
    @Transactional(readOnly = true)
    public List<Project> getProjectsByCategory(String category) {
        return projectRepository.findByCategoryIgnoreCase(category);
    }

    // Retrieve projects by university
    @Transactional(readOnly = true)
    public List<Project> getProjectsByUniversity(String university) {
        return projectRepository.findByUniversityIgnoreCase(university);
    }

    // Retrieve projects by status
    @Transactional(readOnly = true)
    public List<Project> getProjectsByStatus(String status) {
        return projectRepository.findByStatusIgnoreCase(status);
    }

    // Search projects by title
    @Transactional(readOnly = true)
    public List<Project> searchProjects(String title) {
        return projectRepository.findByTitleContainingIgnoreCase(title);
    }

    // Retrieve a project by its ID
    @Transactional(readOnly = true)
    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found.")
                );
    }

    // Delete a project
    @Transactional
    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }
}
