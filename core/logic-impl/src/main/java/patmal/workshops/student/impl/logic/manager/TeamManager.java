
package patmal.workshops.student.impl.logic.manager;

import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.model.*;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import jakarta.annotation.PostConstruct;

import java.util.*;

@Component
public class TeamManager {

    private static final Logger logger =
            LogManager.getLogger(TeamManager.class);

    private final RepositoryManager repository;

    private final int minTeamSize;
    private final int maxTeamSize;
    private final int maxInstructorStudents;

    @Autowired
    public TeamManager(
            RepositoryManager repository,
            @Value("${team.min-students}") int minTeamSize,
            @Value("${team.max-students}") int maxTeamSize,
            @Value("${instructor.max-students}") int maxInstructorStudents) {

        this.repository = repository;
        this.minTeamSize = minTeamSize;
        this.maxTeamSize = maxTeamSize;
        this.maxInstructorStudents = maxInstructorStudents;

        logger.info("TeamManager created");
    }

    @PostConstruct
    public void validateSettings() {

        if (minTeamSize <= 0 ||
                maxTeamSize < minTeamSize ||
                maxInstructorStudents < maxTeamSize) {

            throw new IllegalArgumentException(
                    "Invalid team or instructor settings");
        }

        logger.info(
                "Settings loaded: minTeam={}, maxTeam={}, maxInstructorStudents={}",
                minTeamSize,
                maxTeamSize,
                maxInstructorStudents);
    }

    public Team createTeam(
            String name,
            Workshop workshop,
            List<String> memberIds) {

        if (workshop == null ||
                repository.getWorkshop(workshop.getId()) != workshop ||
                memberIds == null) {

            throw rejected("Invalid workshop or members");
        }

        if (memberIds.size() < minTeamSize ||
                memberIds.size() > maxTeamSize) {

            throw rejected("Invalid team size");
        }

        Instructor instructor = workshop.getInstructor();

        if (instructor == null) {
            throw rejected("Workshop has no instructor");
        }

        List<Student> members = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();

        for (String id : memberIds) {

            if (!seenIds.add(id)) {
                throw rejected("Duplicate student: " + id);
            }

            Student student = repository.getStudent(id);

            if (student == null) {
                throw rejected("Unknown student: " + id);
            }

            if (((StudentImpl) student).getTeam() != null) {
                throw rejected(
                        "Student already belongs to a team: " + id);
            }

            members.add(student);
        }

        int currentStudentCount = 0;

        for (Team team : repository.getTeams()) {

            if (team.getWorkshop().getInstructor() == instructor) {
                currentStudentCount += team.getStudents().size();
            }
        }

        if (currentStudentCount + members.size()
                > maxInstructorStudents) {

            throw rejected("Instructor student limit exceeded");
        }

        // All validations passed before allocating an ID.

        Team team = new TeamImpl(
                repository.nextTeamId(),
                name, workshop, members);

        repository.saveTeam(team);

        for (Student student : members) {
            ((StudentImpl) student).setTeam(team);
        }

        logger.info("Team created: {}", team.getId());

        return team;
    }

    public Team getTeam(Integer id) {
        return repository.getTeam(id);
    }

    public List<Team> getTeams() {
        return repository.getTeams();
    }

    private IllegalArgumentException rejected(String message) {
        logger.warn("Team creation rejected: {}", message);
        return new IllegalArgumentException(message);
    }
}
