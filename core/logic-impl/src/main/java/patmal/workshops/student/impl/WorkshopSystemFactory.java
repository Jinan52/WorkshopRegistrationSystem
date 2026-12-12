
package patmal.workshops.student.impl;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.student.impl.config.WorkshopConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public final class WorkshopSystemFactory {

    private WorkshopSystemFactory() {
    }

    public static WorkshopSystem create() {

        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(
                        WorkshopConfig.class);

        context.registerShutdownHook();

        return context.getBean(WorkshopSystem.class);
    }
}
