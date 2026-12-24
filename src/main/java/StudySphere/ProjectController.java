
package StudySphere;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ProjectController {

    private final ProjectService projectService;
    private final StudentRepository studentRepository;

    public ProjectController(
            ProjectService projectService,
            StudentRepository studentRepository) {

        this.projectService = projectService;
        this.studentRepository = studentRepository;
    }

    // Display all projects
    @GetMapping("/projects")
    public String showProjects(Model model) {

        List<Project> projects = projectService.getAllProjects();

        model.addAttribute("projects", projects);

        return "projects";
    }

    // Display the create project form
    @GetMapping("/projects/create")
    public String showCreateProjectForm(Model model) {

        if (!isLoggedIn()) {
            return "redirect:/login";
        }

        model.addAttribute("project", new Project());

        return "create-project";
    }

    // Save a newly created project
    @PostMapping("/projects/create")
    public String createProject(
            @ModelAttribute("project") Project project,
            RedirectAttributes redirectAttributes) {

        if (!isLoggedIn()) {
            return "redirect:/login";
        }

        try {
            Student currentStudent = getCurrentStudent();

            if (currentStudent == null) {
                return "redirect:/login";
            }

            projectService.createProject(project, currentStudent);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your project has been created successfully!"
            );

            return "redirect:/projects";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            return "redirect:/projects/create";
        }
    }

    // Display an individual project
    @GetMapping("/projects/{id}")
    public String showProjectDetails(
            @PathVariable Long id,
            Model model) {

        try {
            Project project = projectService.getProjectById(id);

            model.addAttribute("project", project);

            return "project-details";

        } catch (IllegalArgumentException e) {
            return "redirect:/projects";
        }
    }

    // Check whether a student is logged in
    private boolean isLoggedIn() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal());
    }

    // Retrieve the currently logged-in student
    private Student getCurrentStudent() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }

        String email = authentication.getName();

        return studentRepository.findByEmail(email).orElse(null);
    }
}
