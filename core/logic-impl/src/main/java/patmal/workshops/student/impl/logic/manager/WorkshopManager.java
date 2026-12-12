package patmal.workshops.student.impl.logic.manager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.Validations;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.WorkshopImpl;

import jakarta.annotation.PostConstruct;

import java.util.List;

@Component
public class WorkshopManager {
    private static final Logger log = LoggerFactory.getLogger(WorkshopManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public WorkshopManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void init() {
        log.info("WorkshopManager initialized");
    }

    public Workshop createWorkshop(String name, String description) {
        Validations.requireText(name, "Workshop name");
        Validations.requireText(description, "Workshop description");

        int id = repository.allocateWorkshopId();
        Workshop workshop = new WorkshopImpl(id, name, description, null);
        repository.saveWorkshop(workshop);
        log.info("Created workshop {} ({})", id, name);
        return workshop;
    }

    public void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop) {
        if (!repository.isRegisteredInstructor(instructor)) {
            throw new IllegalArgumentException("Instructor is not registered with this system");
        }
        Instructor registeredInstructor = instructor;
        Workshop registeredWorkshop = requireRegisteredWorkshop(workshop);
        Instructor currentInstructor = registeredWorkshop.getInstructor();

        if (currentInstructor != null && currentInstructor != registeredInstructor) {
            log.warn("Rejected associating workshop {} with instructor {}; already associated",
                    workshop.getId(), registeredInstructor.getId());
            throw new IllegalArgumentException("Workshop " + workshop.getId()
                    + " is already associated with another instructor");
        }

        ((WorkshopImpl) registeredWorkshop).setInstructor(registeredInstructor);
        log.info("Associated workshop {} with instructor {}",
                registeredWorkshop.getId(), registeredInstructor.getId());
    }

    public List<Workshop> getWorkshops() {
        return repository.findAllWorkshops();
    }

    public Workshop getWorkshop(Integer id) {
        return repository.findWorkshopById(id);
    }

    public Workshop requireRegisteredWorkshop(Workshop workshop) {
        if (!repository.isRegisteredWorkshop(workshop)) {
            throw new IllegalArgumentException("Workshop is not registered with this system");
        }
        return workshop;
    }
}
