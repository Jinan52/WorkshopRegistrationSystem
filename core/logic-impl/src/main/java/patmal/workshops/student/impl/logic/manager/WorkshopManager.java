
package patmal.workshops.student.impl.logic.manager;

import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.model.*;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

@Component
public class WorkshopManager {

    private static final Logger logger =
            LogManager.getLogger(WorkshopManager.class);

    private final RepositoryManager repository;

    @Autowired
    public WorkshopManager(RepositoryManager repository) {
        this.repository = repository;
        logger.info("WorkshopManager created");
    }

    public Workshop createWorkshop(
            String name, String description) {

        Workshop workshop = new WorkshopImpl(
                repository.nextWorkshopId(),
                name, description);

        repository.saveWorkshop(workshop);

        logger.info("Workshop created: {}", workshop.getId());

        return workshop;
    }

    public void associateWorkshopWithInstructor(
            Instructor instructor, Workshop workshop) {

        if (instructor == null || workshop == null ||
                repository.getInstructor(instructor.getId()) != instructor ||
                repository.getWorkshop(workshop.getId()) != workshop) {

            logger.warn("Unknown instructor or workshop");

            throw new IllegalArgumentException(
                    "Unknown instructor or workshop");
        }

        Instructor previous = workshop.getInstructor();

        if (previous == instructor) {
            return;
        }

        if (previous != null) {
            ((InstructorImpl) previous).removeWorkshop(workshop);
        }

        ((WorkshopImpl) workshop).setInstructor(instructor);

        ((InstructorImpl) instructor).addWorkshop(workshop);

        logger.info("Workshop {} associated with instructor {}",
                workshop.getId(), instructor.getId());
    }

    public Workshop getWorkshop(Integer id) {
        return repository.getWorkshop(id);
    }

    public List<Workshop> getWorkshops() {
        return repository.getWorkshops();
    }
}
