
package patmal.workshops.student.impl.logic.manager;

import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

@Component
public class StudentManager {

    private static final Logger logger =
            LogManager.getLogger(StudentManager.class);

    private final RepositoryManager repository;

    @Autowired
    public StudentManager(RepositoryManager repository) {
        this.repository = repository;
        logger.info("StudentManager created");
    }

    public Student createStudent(
            String id, String name, String email) {

        if (email == null ||
                !EmailValidator.getInstance().isValid(email)) {
            logger.warn("Invalid student email: {}", email);
            throw new IllegalArgumentException(
                    "Invalid email address: " + email);
        }

        if (repository.getStudent(id) != null) {
            logger.warn("Duplicate student ID: {}", id);
            throw new IllegalArgumentException(
                    "Student ID already exists: " + id);
        }

        Student student =
                new StudentImpl(id, name, email);

        repository.saveStudent(student);

        logger.info("Student created: {}", id);

        return student;
    }

    public Student getStudent(String id) {
        return repository.getStudent(id);
    }

    public List<Student> getStudents() {
        return repository.getStudents();
    }

    public List<Student> getFreeStudents() {

        List<Student> result = new ArrayList<>();

        for (Student student : repository.getStudents()) {
            if (((StudentImpl) student).getTeam() == null) {
                result.add(student);
            }
        }

        return result;
    }

    public List<Student> getStudentsOfInstructor(
            String instructorId) {

        List<Student> result = new ArrayList<>();

        Instructor instructor =
                repository.getInstructor(instructorId);

        if (instructor == null) {
            return result;
        }

        for (Team team : repository.getTeams()) {
            if (team.getWorkshop().getInstructor() == instructor) {
                result.addAll(team.getStudents());
            }
        }

        return result;
    }

    public List<Student> getStudentsOfWorkshop(
            Integer workshopId) {

        List<Student> result = new ArrayList<>();

        Workshop workshop =
                repository.getWorkshop(workshopId);

        if (workshop == null) {
            return result;
        }

        for (Team team : repository.getTeams()) {
            if (team.getWorkshop() == workshop) {
                result.addAll(team.getStudents());
            }
        }

        return result;
    }
}
