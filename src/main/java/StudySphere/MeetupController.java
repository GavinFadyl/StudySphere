
package StudySphere;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MeetupController {

    private final MeetupService meetupService;
    private final StudentRepository studentRepository;

    public MeetupController(
            MeetupService meetupService,
            StudentRepository studentRepository) {

        this.meetupService = meetupService;
        this.studentRepository = studentRepository;
    }

    // DISPLAY ALL OPEN MEETUPS
    @GetMapping("/meetups")
    public String showMeetups(Model model) {

        model.addAttribute(
                "meetups",
                meetupService.getOpenMeetups()
        );

        // ADD EMPTY MEETUP OBJECT FOR THE FORM IN meetups.html
        model.addAttribute("meetup", new Meetup());

        return "meetups";
    }

    // DISPLAY CREATE MEETUP FORM
    @GetMapping("/meetups/create")
    public String showCreateMeetupForm(
            Authentication authentication,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {

            return "redirect:/login";
        }

        model.addAttribute("meetup", new Meetup());

        return "create-meetup";
    }

    // SAVE NEW MEETUP
    @PostMapping("/meetups/create")
    public String createMeetup(
            @Valid @ModelAttribute("meetup") Meetup meetup,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {

            return "redirect:/login";
        }

        if (result.hasErrors()) {
            return "create-meetup";
        }

        try {

            Student creator = studentRepository
                    .findByEmail(authentication.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Student account not found."
                            )
                    );

            meetupService.createMeetup(meetup, creator);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your meetup has been created successfully!"
            );

            return "redirect:/meetups";

        } catch (IllegalArgumentException e) {

            model.addAttribute(
                    "meetupError",
                    e.getMessage()
            );

            return "create-meetup";
        }
    }
}
