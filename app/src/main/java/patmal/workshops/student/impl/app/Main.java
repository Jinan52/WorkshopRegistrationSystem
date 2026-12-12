
package patmal.workshops.student.impl.app;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.config.WorkshopConfig;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.List;

public class Main {

    private static final Logger logger =
            LogManager.getLogger(Main.class);

    public static void main(String[] args) {

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(
                             WorkshopConfig.class)) {

            WorkshopSystem system =
                    context.getBean(WorkshopSystem.class);

            logger.info("Workshop Registration System started");

            Instructor instructor = system.createInstructor(
                    "i1", "Dana Levi", "dana@univ.edu");

            Workshop javaWorkshop = system.createWorkshop(
                    "Java Workshop", "Learn Java programming");

            Workshop webWorkshop = system.createWorkshop(
                    "Web Development", "Learn web development");

            system.associateWorkshopWithInstructor(
                    instructor, javaWorkshop);

            system.associateWorkshopWithInstructor(
                    instructor, webWorkshop);

            system.createStudent(
                    "s1", "Alice Cohen", "alice@students.edu");

            system.createStudent(
                    "s2", "David Levy", "david@students.edu");

            system.createStudent(
                    "s3", "Sara Ali", "sara@students.edu");

            system.createStudent(
                    "s4", "Adam Smith", "adam@students.edu");

            system.createTeam(
                    "Alpha", javaWorkshop, List.of("s1", "s2"));

            system.createTeam(
                    "Beta", webWorkshop, List.of("s3"));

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
}
