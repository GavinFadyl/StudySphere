
package StudySphere;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Student registerStudent(Student student) {

        String email = student.getEmail().trim()
                .toLowerCase(Locale.ROOT);

        if (studentRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "This email address is already registered."
            );
        }

        student.setEmail(email);

        // Encrypt the password before saving
        student.setPassword(
                passwordEncoder.encode(student.getPassword())
        );

        return studentRepository.save(student);
    }
}
