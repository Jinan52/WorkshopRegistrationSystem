package patmal.workshops.student.impl.logic;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.commons.validator.routines.EmailValidator;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class WorkshopSystemImpl implements WorkshopSystem {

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

    public WorkshopSystemImpl() {
    }

    // ==========================================
    // Instructor
    // ==========================================

    @Override
    public Instructor createInstructor(
            String id, String name, String email) {

        validateEmail(email);

        if (instructors.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Instructor ID already exists: " + id);
        }

        Instructor instructor =
                new InstructorImpl(id, name, email);

        instructors.put(id, instructor);

        return instructor;
    }

    // ==========================================
    // Workshop
    // ==========================================

    @Override
    public Workshop createWorkshop(
            String name, String description) {

        Workshop workshop = new WorkshopImpl(
                nextWorkshopId, name, description);

        workshops.put(nextWorkshopId, workshop);
        nextWorkshopId++;

        return workshop;
    }

    @Override
    public void associateWorkshopWithInstructor(
            Instructor instructor, Workshop workshop) {

        if (instructor == null || workshop == null ||
                instructors.get(instructor.getId()) != instructor ||
                workshops.get(workshop.getId()) != workshop) {

            throw new IllegalArgumentException(
                    "Unknown instructor or workshop");
        }

        WorkshopImpl actualWorkshop =
                (WorkshopImpl) workshop;

        Instructor previous = workshop.getInstructor();

        if (previous == instructor) {
            return;
        }

        if (previous != null) {
            ((InstructorImpl) previous)
                    .removeWorkshop(workshop);
        }

        actualWorkshop.setInstructor(instructor);

        ((InstructorImpl) instructor)
                .addWorkshop(workshop);
    }

    // ==========================================
    // Student
    // ==========================================

    @Override
    public Student createStudent(
            String id, String name, String email) {

        validateEmail(email);

        if (students.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Student ID already exists: " + id);
        }

        Student student =
                new StudentImpl(id, name, email);

        students.put(id, student);

        return student;
    }

    // ==========================================
    // Team
    // ==========================================

    @Override
    public Team createTeam(
            String name,
            Workshop workshop,
            List<String> memberIds) {

        if (workshop == null ||
                workshops.get(workshop.getId()) != workshop ||
                memberIds == null) {

            throw new IllegalArgumentException(
                    "Invalid workshop or members");
        }

        List<Student> members = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();

        // Validate all members before changing system state.

        for (String id : memberIds) {

            if (!seenIds.add(id)) {
                throw new IllegalArgumentException(
                        "Duplicate student: " + id);
            }

            Student student = students.get(id);

            if (student == null) {
                throw new IllegalArgumentException(
                        "Unknown student: " + id);
            }

            if (((StudentImpl) student).getTeam() != null) {
                throw new IllegalArgumentException(
                        "Student already belongs to a team: " + id);
            }

            members.add(student);
        }

        Team team = new TeamImpl(
                nextTeamId, name, workshop, members);

        teams.put(nextTeamId, team);
        nextTeamId++;

        for (Student student : members) {
            ((StudentImpl) student).setTeam(team);
        }

        return team;
    }

    // ==========================================
    // Queries
    // ==========================================

    @Override
    public List<Team> getTeams() {
        return new ArrayList<>(teams.values());
    }

    @Override
    public Team getTeam(Integer id) {
        return teams.get(id);
    }

    @Override
    public List<Student> getStudents() {
        return new ArrayList<>(students.values());
    }

    @Override
    public Student getStudent(String id) {
        return students.get(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return new ArrayList<>(workshops.values());
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshops.get(id);
    }

    @Override
    public List<Instructor> getInstructors() {
        return new ArrayList<>(instructors.values());
    }

    @Override
    public Instructor getInstructor(String id) {
        return instructors.get(id);
    }

    @Override
    public List<Student> getFreeStudents() {

        List<Student> freeStudents = new ArrayList<>();

        for (Student student : students.values()) {

            if (((StudentImpl) student).getTeam() == null) {
                freeStudents.add(student);
            }
        }

        return freeStudents;
    }

    @Override
    public List<Student> getStudentsOfInstructor(
            String instructorId) {

        List<Student> result = new ArrayList<>();

        Instructor instructor = instructors.get(instructorId);

        if (instructor == null) {
            return result;
        }

        for (Team team : teams.values()) {

            if (team.getWorkshop().getInstructor() == instructor) {
                result.addAll(team.getStudents());
            }
        }

        return result;
    }

    @Override
    public List<Student> getStudentsOfWorkshop(
            Integer workshopId) {

        List<Student> result = new ArrayList<>();

        Workshop workshop = workshops.get(workshopId);

        if (workshop == null) {
            return result;
        }

        for (Team team : teams.values()) {

            if (team.getWorkshop() == workshop) {
                result.addAll(team.getStudents());
            }
        }

        return result;
    }

    // ==========================================
    // EX2 - Email Validation
    // ==========================================

    private void validateEmail(String email) {

        if (email == null ||
                !EmailValidator.getInstance().isValid(email)) {

            throw new IllegalArgumentException(
                    "Invalid email address: " + email);
        }
    }

    // ==========================================
    // EX2 - JSON Export: Instructors
    // ==========================================

    @Override
    public void exportInstructorsDataToJson(File file) {

        List<Map<String, Object>> result =
                new ArrayList<>();

        for (Instructor instructor : instructors.values()) {

            Map<String, Object> instructorData =
                    instructorDetails(instructor);

            List<Map<String, Object>> workshopList =
                    new ArrayList<>();

            for (Workshop workshop : workshops.values()) {

                if (workshop.getInstructor() != instructor) {
                    continue;
                }

                Map<String, Object> workshopData =
                        workshopDetails(workshop);

                List<Map<String, Object>> teamList =
                        new ArrayList<>();

                for (Team team : teams.values()) {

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

    @Override
    public void exportStudentsDataToJson(File file) {

        List<Map<String, Object>> result =
                new ArrayList<>();

        for (Student student : students.values()) {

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

    @Override
    public void exportTeamsDataToJson(File file) {

        List<Map<String, Object>> result =
                new ArrayList<>();

        for (Team team : teams.values()) {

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