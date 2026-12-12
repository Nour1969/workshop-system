package patmal.workshops.student.impl.logic.manager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.Validations;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.StudentImpl;

import jakarta.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class StudentManager {
    private static final Logger log = LoggerFactory.getLogger(StudentManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public StudentManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void init() {
        log.info("StudentManager initialized");
    }

    public Student createStudent(String id, String name, String email) {
        Validations.requireText(id, "Student ID");
        Validations.requireText(name, "Student name");
        Validations.requireEmail(email, "Student email");
        if (repository.findStudentById(id) != null) {
            log.warn("Rejected duplicate student ID {}", id);
            throw new IllegalArgumentException("A student with ID " + id + " already exists");
        }

        Student student = new StudentImpl(id, name, email, null, null, Collections.emptyList());
        repository.saveStudent(student);
        log.info("Created student {}", id);
        return student;
    }

    public List<Student> getStudents() {
        return repository.findAllStudents();
    }

    public Student getStudent(String id) {
        return repository.findStudentById(id);
    }

    public List<Student> getFreeStudents() {
        return repository.findFreeStudents();
    }

    public List<Student> getStudentsOfInstructor(String instructorId) {
        Instructor instructor = repository.findInstructorById(instructorId);
        if (instructor == null) {
            return Collections.emptyList();
        }

        List<Student> instructorStudents = new ArrayList<>();
        for (Student student : repository.findAllStudents()) {
            if (student.getInstructor() == instructor) {
                instructorStudents.add(student);
            }
        }
        return Collections.unmodifiableList(instructorStudents);
    }

    public List<Student> getStudentsOfWorkshop(Integer workshopId) {
        Workshop workshop = repository.findWorkshopById(workshopId);
        if (workshop == null) {
            return Collections.emptyList();
        }

        List<Student> workshopStudents = new ArrayList<>();
        for (Team team : repository.findAllTeams()) {
            if (team.getWorkshop() == workshop) {
                workshopStudents.addAll(team.getStudents());
            }
        }
        return Collections.unmodifiableList(workshopStudents);
    }
}
