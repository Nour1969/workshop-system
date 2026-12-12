package patmal.workshops.student.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.student.impl.config.WorkshopConfig;

public final class WorkshopSystemFactory {
    private static final Logger log = LoggerFactory.getLogger(WorkshopSystemFactory.class);

    private WorkshopSystemFactory() {
    }

    public static WorkshopSystem create() {
        log.info("Creating a new WorkshopSystem Spring context");
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(WorkshopConfig.class);
        return context.getBean(WorkshopSystem.class);
    }
}
