
package patmal.workshops.student.impl.logic;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.logic.manager.*;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.List;

@Component
public class WorkshopSystemImpl implements WorkshopSystem {

    private static final Logger logger =
            LogManager.getLogger(WorkshopSystemImpl.class);

    private final InstructorManager instructorManager;
    private final StudentManager studentManager;
    private final WorkshopManager workshopManager;
    private final TeamManager teamManager;
    private final ExportManager exportManager;

    @Autowired
    public WorkshopSystemImpl(
            InstructorManager instructorManager,
            StudentManager studentManager,
            WorkshopManager workshopManager,
            TeamManager teamManager,
            ExportManager exportManager) {

        this.instructorManager = instructorManager;
        this.studentManager = studentManager;
        this.workshopManager = workshopManager;
        this.teamManager = teamManager;
        this.exportManager = exportManager;

        logger.info("WorkshopSystem facade created");
    }

    @Override
    public Instructor createInstructor(
            String id, String name, String email) {
        return instructorManager.createInstructor(id, name, email);
    }

    @Override
    public Student createStudent(
            String id, String name, String email) {
        return studentManager.createStudent(id, name, email);
    }

    @Override
    public Workshop createWorkshop(
            String name, String description) {
        return workshopManager.createWorkshop(name, description);
    }

    @Override
    public void associateWorkshopWithInstructor(
            Instructor instructor, Workshop workshop) {
        workshopManager.associateWorkshopWithInstructor(
                instructor, workshop);
    }

    @Override
    public Team createTeam(
            String name, Workshop workshop,
            List<String> memberIds) {
        return teamManager.createTeam(name, workshop, memberIds);
    }

    @Override
    public List<Team> getTeams() {
        return teamManager.getTeams();
    }

    @Override
    public Team getTeam(Integer id) {
        return teamManager.getTeam(id);
    }

    @Override
    public List<Student> getStudents() {
        return studentManager.getStudents();
    }

    @Override
    public Student getStudent(String id) {
        return studentManager.getStudent(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return workshopManager.getWorkshops();
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshopManager.getWorkshop(id);
    }

    @Override
    public List<Instructor> getInstructors() {
        return instructorManager.getInstructors();
    }

    @Override
    public Instructor getInstructor(String id) {
        return instructorManager.getInstructor(id);
    }

    @Override
    public List<Student> getFreeStudents() {
        return studentManager.getFreeStudents();
    }

    @Override
    public List<Student> getStudentsOfInstructor(
            String instructorId) {
        return studentManager.getStudentsOfInstructor(instructorId);
    }

    @Override
    public List<Student> getStudentsOfWorkshop(
            Integer workshopId) {
        return studentManager.getStudentsOfWorkshop(workshopId);
    }

    @Override
    public void exportInstructorsDataToJson(File file) {
        exportManager.exportInstructorsDataToJson(file);
    }

    @Override
    public void exportStudentsDataToJson(File file) {
        exportManager.exportStudentsDataToJson(file);
    }

    @Override
    public void exportTeamsDataToJson(File file) {
        exportManager.exportTeamsDataToJson(file);
    }
}
