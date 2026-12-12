
package patmal.workshops.student.impl.logic.manager;

import patmal.workshops.api.model.Instructor;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

@Component
public class InstructorManager {

    private static final Logger logger =
            LogManager.getLogger(InstructorManager.class);

    private final RepositoryManager repository;

    @Autowired
    public InstructorManager(RepositoryManager repository) {
        this.repository = repository;
        logger.info("InstructorManager created");
    }

    public Instructor createInstructor(
            String id, String name, String email) {

        if (email == null ||
                !EmailValidator.getInstance().isValid(email)) {
            logger.warn("Invalid instructor email: {}", email);
            throw new IllegalArgumentException(
                    "Invalid email address: " + email);
        }

        if (repository.getInstructor(id) != null) {
            logger.warn("Duplicate instructor ID: {}", id);
            throw new IllegalArgumentException(
                    "Instructor ID already exists: " + id);
        }

        Instructor instructor =
                new InstructorImpl(id, name, email);

        repository.saveInstructor(instructor);

        logger.info("Instructor created: {}", id);

        return instructor;
    }

    public Instructor getInstructor(String id) {
        return repository.getInstructor(id);
    }

    public List<Instructor> getInstructors() {
        return repository.getInstructors();
    }
}
