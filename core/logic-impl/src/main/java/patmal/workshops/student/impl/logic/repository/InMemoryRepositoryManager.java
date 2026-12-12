
package patmal.workshops.student.impl.logic.repository;

import patmal.workshops.api.model.*;
import org.springframework.stereotype.Repository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import jakarta.annotation.PreDestroy;

import java.util.*;

@Repository
public class InMemoryRepositoryManager
        implements RepositoryManager {

    private static final Logger logger =
            LogManager.getLogger(InMemoryRepositoryManager.class);

    private final Map<String, Instructor> instructors =
            new LinkedHashMap<>();

    private final Map<String, Student> students =
            new LinkedHashMap<>();

    private final Map<Integer, Workshop> workshops =
            new LinkedHashMap<>();

    private final Map<Integer, Team> teams =
            new LinkedHashMap<>();

    private int nextWorkshopId = 1;
    private int nextTeamId = 1;

    public InMemoryRepositoryManager() {
        logger.info("In-memory repository created");
    }

    @Override
    public void saveInstructor(Instructor instructor) {
        instructors.put(instructor.getId(), instructor);
    }

    @Override
    public Instructor getInstructor(String id) {
        return instructors.get(id);
    }

    @Override
    public List<Instructor> getInstructors() {
        return new ArrayList<>(instructors.values());
    }

    @Override
    public void saveStudent(Student student) {
        students.put(student.getId(), student);
    }

    @Override
    public Student getStudent(String id) {
        return students.get(id);
    }

    @Override
    public List<Student> getStudents() {
        return new ArrayList<>(students.values());
    }

    @Override
    public void saveWorkshop(Workshop workshop) {
        workshops.put(workshop.getId(), workshop);
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshops.get(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return new ArrayList<>(workshops.values());
    }

    @Override
    public void saveTeam(Team team) {
        teams.put(team.getId(), team);
    }

    @Override
    public Team getTeam(Integer id) {
        return teams.get(id);
    }

    @Override
    public List<Team> getTeams() {
        return new ArrayList<>(teams.values());
    }

    @Override
    public int nextWorkshopId() {
        return nextWorkshopId++;
    }

    @Override
    public int nextTeamId() {
        return nextTeamId++;
    }

    @PreDestroy
    public void onClose() {
        logger.info(
            "Repository closing: {} students, {} teams, {} workshops",
            students.size(),
            teams.size(),
            workshops.size()
        );
    }
}
