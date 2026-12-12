
package patmal.workshops.student.impl.logic.manager;

import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class ExportManager {

    private static final Logger logger =
            LogManager.getLogger(ExportManager.class);

    private final RepositoryManager repository;

    @Autowired
    public ExportManager(RepositoryManager repository) {
        this.repository = repository;
        logger.info("ExportManager created");
    }

public void exportInstructorsDataToJson(File file) {

        List<Map<String, Object>> result =
                new ArrayList<>();

        for (Instructor instructor : repository.getInstructors()) {

            Map<String, Object> instructorData =
                    instructorDetails(instructor);

            List<Map<String, Object>> workshopList =
                    new ArrayList<>();

            for (Workshop workshop : repository.getWorkshops()) {

                if (workshop.getInstructor() != instructor) {
                    continue;
                }

                Map<String, Object> workshopData =
                        workshopDetails(workshop);

                List<Map<String, Object>> teamList =
                        new ArrayList<>();

                for (Team team : repository.getTeams()) {

                    if (team.getWorkshop() == workshop) {

                        Map<String, Object> teamData =
                                teamDetails(team);

                        teamData.put(
                                "students",
                                studentDetailsList(
                                        team.getStudents()));

                        teamList.add(teamData);
                    }
                }

                workshopData.put("teams", teamList);

                workshopList.add(workshopData);
            }

            instructorData.put("workshops", workshopList);

            result.add(instructorData);
        }

        writeJson(file, result);
    }

    // ==========================================
    // EX2 - JSON Export: Students
    // ==========================================

    
    public void exportStudentsDataToJson(File file) {

        List<Map<String, Object>> result =
                new ArrayList<>();

        for (Student student : repository.getStudents()) {

            Map<String, Object> studentData =
                    studentDetails(student);

            Team team = ((StudentImpl) student).getTeam();

            if (team == null) {

                studentData.put("team", null);

            } else {

                Map<String, Object> teamData =
                        teamDetails(team);

                List<String> studentIds =
                        new ArrayList<>();

                for (Student member : team.getStudents()) {
                    studentIds.add(member.getId());
                }

                teamData.put("studentIds", studentIds);

                teamData.put(
                        "workshop",
                        workshopWithInstructor(
                                team.getWorkshop()));

                studentData.put("team", teamData);
            }

            result.add(studentData);
        }

        writeJson(file, result);
    }

    // ==========================================
    // EX2 - JSON Export: Teams
    // ==========================================

    
    public void exportTeamsDataToJson(File file) {

        List<Map<String, Object>> result =
                new ArrayList<>();

        for (Team team : repository.getTeams()) {

            Map<String, Object> teamData =
                    teamDetails(team);

            teamData.put(
                    "students",
                    studentDetailsList(team.getStudents()));

            teamData.put(
                    "workshop",
                    workshopWithInstructor(
                            team.getWorkshop()));

            result.add(teamData);
        }

        writeJson(file, result);
    }

    // ==========================================
    // JSON Helper Methods
    // ==========================================

    private Map<String, Object> instructorDetails(
            Instructor instructor) {

        if (instructor == null) {
            return null;
        }

        Map<String, Object> data =
                new LinkedHashMap<>();

        data.put("id", instructor.getId());
        data.put("name", instructor.getName());
        data.put("email", instructor.getEmail());

        return data;
    }

    private Map<String, Object> studentDetails(
            Student student) {

        Map<String, Object> data =
                new LinkedHashMap<>();

        data.put("id", student.getId());
        data.put("name", student.getName());
        data.put("email", student.getEmail());

        return data;
    }

    private Map<String, Object> workshopDetails(
            Workshop workshop) {

        Map<String, Object> data =
                new LinkedHashMap<>();

        data.put("id", workshop.getId());
        data.put("name", workshop.getName());
        data.put("description", workshop.getDescription());

        return data;
    }

    private Map<String, Object> teamDetails(Team team) {

        Map<String, Object> data =
                new LinkedHashMap<>();

        data.put("id", team.getId());
        data.put("name", team.getName());

        return data;
    }

    private List<Map<String, Object>> studentDetailsList(
            List<Student> studentList) {

        List<Map<String, Object>> result =
                new ArrayList<>();

        for (Student student : studentList) {
            result.add(studentDetails(student));
        }

        return result;
    }

    private Map<String, Object> workshopWithInstructor(
            Workshop workshop) {

        Map<String, Object> data =
                workshopDetails(workshop);

        data.put(
                "instructor",
                instructorDetails(workshop.getInstructor()));

        return data;
    }

    // ==========================================
    // JSON File Writer
    // ==========================================

    private void writeJson(File file, Object data) {

        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .create();

        try (var writer = Files.newBufferedWriter(
                file.toPath(), StandardCharsets.UTF_8)) {

            gson.toJson(data, writer);

        } catch (IOException e) {

            throw new UncheckedIOException(e);
        }
    }
}
