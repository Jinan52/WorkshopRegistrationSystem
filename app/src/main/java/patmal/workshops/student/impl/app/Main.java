package patmal.workshops.student.impl.app;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.WorkshopSystemImpl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.List;

public class Main {

    private static final Logger logger =
            LogManager.getLogger(Main.class);

    public static void main(String[] args) {

        WorkshopSystem system = new WorkshopSystemImpl();

        logger.info("Workshop Registration System started");

        // Create instructor
        Instructor instructor = system.createInstructor(
                "i1", "Dana Levi", "dana@univ.edu");

        // Create workshops
        Workshop javaWorkshop = system.createWorkshop(
                "Java Workshop", "Learn Java programming");

        Workshop webWorkshop = system.createWorkshop(
                "Web Development", "Learn web development");

        // Associate workshops with instructor
        system.associateWorkshopWithInstructor(
                instructor, javaWorkshop);

        system.associateWorkshopWithInstructor(
                instructor, webWorkshop);

        // Create students
        system.createStudent(
                "s1", "Alice Cohen", "alice@students.edu");

        system.createStudent(
                "s2", "David Levy", "david@students.edu");

        system.createStudent(
                "s3", "Sara Ali", "sara@students.edu");

        system.createStudent(
                "s4", "Adam Smith", "adam@students.edu");

        // Create teams
        system.createTeam(
                "Alpha", javaWorkshop, List.of("s1", "s2"));

        system.createTeam(
                "Beta", webWorkshop, List.of("s3"));

        // Student s4 remains free

        logger.info("Created {} instructors",
                system.getInstructors().size());

        logger.info("Created {} workshops",
                system.getWorkshops().size());

        logger.info("Created {} students",
                system.getStudents().size());

        logger.info("Created {} teams",
                system.getTeams().size());

        logger.info("Free students: {}",
                system.getFreeStudents().size());

        // Export JSON files
        File instructorsFile = new File("instructors.json");
        File studentsFile = new File("students.json");
        File teamsFile = new File("teams.json");

        system.exportInstructorsDataToJson(instructorsFile);
        system.exportStudentsDataToJson(studentsFile);
        system.exportTeamsDataToJson(teamsFile);

        logger.info("Exported: {}",
                instructorsFile.getAbsolutePath());

        logger.info("Exported: {}",
                studentsFile.getAbsolutePath());

        logger.info("Exported: {}",
                teamsFile.getAbsolutePath());

        logger.info("Application finished successfully");
    }
}