package patmal.workshops.student.impl.logic.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import jakarta.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class InMemoryWorkshopRepository implements WorkshopRepository {
    private static final Logger log = LoggerFactory.getLogger(InMemoryWorkshopRepository.class);

    private final Map<String, Instructor> instructors = new LinkedHashMap<>();
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<Integer, Workshop> workshops = new LinkedHashMap<>();
    private final Map<Integer, Team> teams = new LinkedHashMap<>();
    private final Map<String, Integer> studentTeamIds = new LinkedHashMap<>();
    private int nextWorkshopId = 1;
    private int nextTeamId = 1;

    @Autowired
    public InMemoryWorkshopRepository() {
    }

    @PostConstruct
    public void init() {
        log.info("In-memory workshop repository initialized");
    }

    @Override
    public void saveInstructor(Instructor instructor) {
        instructors.put(instructor.getId(), instructor);
    }

    @Override
    public Instructor findInstructorById(String id) {
        return instructors.get(id);
    }

    @Override
    public List<Instructor> findAllInstructors() {
        return snapshot(instructors);
    }

    @Override
    public boolean isRegisteredInstructor(Instructor instructor) {
        return instructor != null && instructors.get(instructor.getId()) == instructor;
    }

    @Override
    public void saveStudent(Student student) {
        students.put(student.getId(), student);
    }

    @Override
    public Student findStudentById(String id) {
        return students.get(id);
    }

    @Override
    public List<Student> findAllStudents() {
        return snapshot(students);
    }

    @Override
    public int allocateWorkshopId() {
        return nextWorkshopId++;
    }

    @Override
    public void saveWorkshop(Workshop workshop) {
        workshops.put(workshop.getId(), workshop);
    }

    @Override
    public Workshop findWorkshopById(Integer id) {
        return workshops.get(id);
    }

    @Override
    public List<Workshop> findAllWorkshops() {
        return snapshot(workshops);
    }

    @Override
    public boolean isRegisteredWorkshop(Workshop workshop) {
        return workshop != null && workshops.get(workshop.getId()) == workshop;
    }

    @Override
    public int allocateTeamId() {
        return nextTeamId++;
    }

    @Override
    public void saveTeam(Team team) {
        teams.put(team.getId(), team);
    }

    @Override
    public Team findTeamById(Integer id) {
        return teams.get(id);
    }

    @Override
    public List<Team> findAllTeams() {
        return snapshot(teams);
    }

    @Override
    public void assignStudentToTeam(String studentId, Integer teamId) {
        studentTeamIds.put(studentId, teamId);
    }

    @Override
    public Integer findTeamIdByStudentId(String studentId) {
        return studentTeamIds.get(studentId);
    }

    @Override
    public boolean isStudentAssignedToTeam(String studentId) {
        return studentTeamIds.containsKey(studentId);
    }

    @Override
    public List<Student> findFreeStudents() {
        List<Student> freeStudents = new ArrayList<>();
        for (Map.Entry<String, Student> entry : students.entrySet()) {
            if (!studentTeamIds.containsKey(entry.getKey())) {
                freeStudents.add(entry.getValue());
            }
        }
        return Collections.unmodifiableList(freeStudents);
    }

    private static <K, V> List<V> snapshot(Map<K, V> values) {
        return Collections.unmodifiableList(new ArrayList<>(values.values()));
    }
}
