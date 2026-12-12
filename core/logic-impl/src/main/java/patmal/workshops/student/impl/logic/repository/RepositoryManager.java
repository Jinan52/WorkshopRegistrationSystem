
package patmal.workshops.student.impl.logic.repository;

import patmal.workshops.api.model.*;
import java.util.List;

public interface RepositoryManager {

    void saveInstructor(Instructor instructor);
    Instructor getInstructor(String id);
    List<Instructor> getInstructors();

    void saveStudent(Student student);
    Student getStudent(String id);
    List<Student> getStudents();

    void saveWorkshop(Workshop workshop);
    Workshop getWorkshop(Integer id);
    List<Workshop> getWorkshops();

    void saveTeam(Team team);
    Team getTeam(Integer id);
    List<Team> getTeams();

    int nextWorkshopId();
    int nextTeamId();
}
