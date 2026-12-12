package patmal.workshops.student.impl.logic.manager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.Validations;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;

import jakarta.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.List;

@Component
public class TeamManager {
    private static final Logger log = LoggerFactory.getLogger(TeamManager.class);

    private final WorkshopRepository repository;
    private final int minTeamSize;
    private final int maxTeamSize;
    private final int maxStudentsPerInstructor;

    @Autowired
    public TeamManager(
            WorkshopRepository repository,
            @Value("${team.min-students}") int minTeamSize,
            @Value("${team.max-students}") int maxTeamSize,
            @Value("${instructor.max-students}") int maxStudentsPerInstructor) {
        this.repository = repository;
        this.minTeamSize = minTeamSize;
        this.maxTeamSize = maxTeamSize;
        this.maxStudentsPerInstructor = maxStudentsPerInstructor;
    }

    @PostConstruct
    public void validateSettings() {
        if (minTeamSize <= 0) {
            throw new IllegalStateException("team.min-students must be positive, got " + minTeamSize);
        }
        if (maxTeamSize < minTeamSize) {
            throw new IllegalStateException(
                    "team.max-students (" + maxTeamSize + ") must be >= team.min-students (" + minTeamSize + ")");
        }
        if (maxStudentsPerInstructor <= 0) {
            throw new IllegalStateException(
                    "instructor.max-students must be positive, got " + maxStudentsPerInstructor);
        }
        log.info("TeamManager initialized with minTeamSize={}, maxTeamSize={}, maxStudentsPerInstructor={}",
                minTeamSize, maxTeamSize, maxStudentsPerInstructor);
    }

    public Team createTeam(String name, Workshop workshop, List<String> studentIds) {
        Validations.requireText(name, "Team name");
        if (!repository.isRegisteredWorkshop(workshop)) {
            throw new IllegalArgumentException("Workshop is not registered with this system");
        }
        Workshop registeredWorkshop = workshop;
        if (studentIds == null) {
            throw new IllegalArgumentException("A team must contain a list of student IDs");
        }
        if (studentIds.size() < minTeamSize) {
            log.warn("Rejected team '{}': size {} is below minimum {}", name, studentIds.size(), minTeamSize);
            throw new IllegalArgumentException(
                    "A team must contain at least " + minTeamSize + " student(s)");
        }
        if (studentIds.size() > maxTeamSize) {
            log.warn("Rejected team '{}': size {} exceeds maximum {}", name, studentIds.size(), maxTeamSize);
            throw new IllegalArgumentException(
                    "A team must contain at most " + maxTeamSize + " student(s)");
        }

        List<Student> teamStudents = new ArrayList<>();
        List<String> uniqueStudentIds = new ArrayList<>();
        for (String studentId : studentIds) {
            Validations.requireText(studentId, "Student ID");
            if (uniqueStudentIds.contains(studentId)) {
                log.warn("Rejected team '{}': student {} appears more than once", name, studentId);
                throw new IllegalArgumentException("Student " + studentId + " appears more than once");
            }
            Student student = repository.findStudentById(studentId);
            if (student == null) {
                log.warn("Rejected team '{}': unknown student {}", name, studentId);
                throw new IllegalArgumentException("No student exists with ID " + studentId);
            }
            if (repository.isStudentAssignedToTeam(studentId)) {
                log.warn("Rejected team '{}': student {} already belongs to a team", name, studentId);
                throw new IllegalArgumentException("Student " + studentId + " already belongs to a team");
            }
            uniqueStudentIds.add(studentId);
            teamStudents.add(student);
        }

        Instructor instructor = registeredWorkshop.getInstructor();
        if (instructor == null) {
            log.warn("Rejected team '{}': workshop {} has no instructor", name, registeredWorkshop.getId());
            throw new IllegalArgumentException(
                    "A team can register only to a workshop that already has an instructor");
        }

        int currentInstructorStudents = countStudentsOfInstructor(instructor);
        if (currentInstructorStudents + teamStudents.size() > maxStudentsPerInstructor) {
            log.warn("Rejected team '{}': instructor {} would have {} students (max {})",
                    name, instructor.getId(),
                    currentInstructorStudents + teamStudents.size(),
                    maxStudentsPerInstructor);
            throw new IllegalArgumentException(
                    "Instructor " + instructor.getId() + " cannot teach more than "
                            + maxStudentsPerInstructor + " students");
        }

        int teamId = repository.allocateTeamId();
        TeamImpl team = new TeamImpl(teamId, name, teamStudents, registeredWorkshop);
        repository.saveTeam(team);
        for (int i = 0; i < teamStudents.size(); i++) {
            Student student = teamStudents.get(i);
            repository.assignStudentToTeam(uniqueStudentIds.get(i), teamId);
            if (student instanceof StudentImpl) {
                StudentImpl studentImpl = (StudentImpl) student;
                studentImpl.setTeamName(name);
                studentImpl.setInstructor(instructor);
                List<Student> teamMates = new ArrayList<>(teamStudents);
                teamMates.remove(student);
                studentImpl.setTeamMates(teamMates);
            }
        }
        log.info("Created team {} ({}) with {} student(s) in workshop {}",
                teamId, name, teamStudents.size(), registeredWorkshop.getId());
        return team;
    }

    public List<Team> getTeams() {
        return repository.findAllTeams();
    }

    public Team getTeam(Integer id) {
        return repository.findTeamById(id);
    }

    private int countStudentsOfInstructor(Instructor instructor) {
        int count = 0;
        for (Team team : repository.findAllTeams()) {
            Workshop workshop = team.getWorkshop();
            if (workshop != null && workshop.getInstructor() == instructor) {
                count += team.getStudents().size();
            }
        }
        return count;
    }
}
