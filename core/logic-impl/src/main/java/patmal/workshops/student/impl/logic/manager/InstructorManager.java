package patmal.workshops.student.impl.logic.manager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.student.impl.logic.Validations;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.InstructorImpl;

import jakarta.annotation.PostConstruct;

import java.util.Collections;
import java.util.List;

@Component
public class InstructorManager {
    private static final Logger log = LoggerFactory.getLogger(InstructorManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public InstructorManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void init() {
        log.info("InstructorManager initialized");
    }

    public Instructor createInstructor(String id, String name, String email) {
        Validations.requireText(id, "Instructor ID");
        Validations.requireText(name, "Instructor name");
        Validations.requireEmail(email, "Instructor email");
        if (repository.findInstructorById(id) != null) {
            log.warn("Rejected duplicate instructor ID {}", id);
            throw new IllegalArgumentException("An instructor with ID " + id + " already exists");
        }

        Instructor instructor = new InstructorImpl(id, name, email, Collections.emptyList());
        repository.saveInstructor(instructor);
        log.info("Created instructor {}", id);
        return instructor;
    }

    public List<Instructor> getInstructors() {
        return repository.findAllInstructors();
    }

    public Instructor getInstructor(String id) {
        return repository.findInstructorById(id);
    }

    public Instructor requireRegisteredInstructor(Instructor instructor) {
        if (!repository.isRegisteredInstructor(instructor)) {
            throw new IllegalArgumentException("Instructor is not registered with this system");
        }
        return instructor;
    }
}
