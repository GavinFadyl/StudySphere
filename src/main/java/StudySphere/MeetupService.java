
package StudySphere;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.List;
import java.util.Locale;

@Service
public class MeetupService {

    private final MeetupRepository meetupRepository;

    public MeetupService(MeetupRepository meetupRepository) {
        this.meetupRepository = meetupRepository;
    }

    @Transactional
    public Meetup createMeetup(Meetup meetup, Student creator) {

        if (creator == null) {
            throw new IllegalArgumentException(
                    "You must be logged in to create a meetup."
            );
        }

        if (meetup.getFormat() == null
                || meetup.getFormat().isBlank()) {
            throw new IllegalArgumentException(
                    "Please select a meetup format."
            );
        }

        String format = meetup.getFormat().trim();

        if (format.equalsIgnoreCase("Online")) {

            meetup.setFormat("Online");

            if (meetup.getMeetingPlatform() == null
                    || meetup.getMeetingPlatform().isBlank()) {
                throw new IllegalArgumentException(
                        "Please select Google Meet or Zoom."
                );
            }

            String platform =
                    meetup.getMeetingPlatform().trim();

            if (!platform.equalsIgnoreCase("Google Meet")
                    && !platform.equalsIgnoreCase("Zoom")) {
                throw new IllegalArgumentException(
                        "Only Google Meet and Zoom are supported."
                );
            }

            meetup.setMeetingPlatform(
                    platform.equalsIgnoreCase("Google Meet")
                            ? "Google Meet"
                            : "Zoom"
            );

            if (meetup.getMeetingLink() == null
                    || meetup.getMeetingLink().isBlank()) {
                throw new IllegalArgumentException(
                        "Please provide your meeting link."
                );
            }

            if (!isValidMeetingLink(
                    meetup.getMeetingPlatform(),
                    meetup.getMeetingLink().trim())) {

                throw new IllegalArgumentException(
                        "Please enter a valid "
                                + meetup.getMeetingPlatform()
                                + " meeting link."
                );
            }

            meetup.setMeetingLink(
                    meetup.getMeetingLink().trim()
            );

            meetup.setLocation(null);

        } else if (format.equalsIgnoreCase("Offline")) {

            meetup.setFormat("Offline");

            if (meetup.getLocation() == null
                    || meetup.getLocation().isBlank()) {
                throw new IllegalArgumentException(
                        "Please provide the physical meetup location."
                );
            }

            meetup.setLocation(meetup.getLocation().trim());

            meetup.setMeetingPlatform(null);
            meetup.setMeetingLink(null);
            meetup.setMeetingId(null);
            meetup.setMeetingPasscode(null);

        } else {
            throw new IllegalArgumentException(
                    "Please select Online or Offline."
            );
        }

        meetup.setCreator(creator);
        meetup.setStatus("Open");

        return meetupRepository.save(meetup);
    }

    private boolean isValidMeetingLink(
            String platform,
            String link) {

        try {
            URI uri = URI.create(link);

            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null) {
                return false;
            }

            String host = uri.getHost().toLowerCase(Locale.ROOT);

            if (platform.equalsIgnoreCase("Google Meet")) {
                return host.equals("meet.google.com");
            }

            if (platform.equalsIgnoreCase("Zoom")) {
                return host.equals("zoom.us")
                        || host.endsWith(".zoom.us");
            }

        } catch (IllegalArgumentException e) {
            return false;
        }

        return false;
    }

    public List<Meetup> getAllMeetups() {
        return meetupRepository.findAll();
    }

    public List<Meetup> getOpenMeetups() {
        return meetupRepository.findByStatusIgnoreCase("Open");
    }

    public List<Meetup> getMeetupsByStudent(Long studentId) {
        return meetupRepository.findByCreatorId(studentId);
    }

    public List<Meetup> getMeetupsByCategory(String category) {
        return meetupRepository.findByCategoryIgnoreCase(category);
    }

    public List<Meetup> getMeetupsByUniversity(String university) {
        return meetupRepository.findByUniversityIgnoreCase(university);
    }

    public List<Meetup> getMeetupsByFormat(String format) {
        return meetupRepository.findByFormatIgnoreCase(format);
    }

    public List<Meetup> searchMeetups(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAllMeetups();
        }

        return meetupRepository.findByTitleContainingIgnoreCase(
                keyword.trim()
        );
    }

    public java.util.Optional<Meetup> getMeetupById(Long id) {
        return meetupRepository.findById(id);
    }

    @Transactional
    public void deleteMeetup(Long id) {
        meetupRepository.deleteById(id);
    }
}
