package patmal.workshops.student.impl.logic.repository;

import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import java.util.List;

public interface WorkshopRepository {
    void saveInstructor(Instructor instructor);

    Instructor findInstructorById(String id);

    List<Instructor> findAllInstructors();

    boolean isRegisteredInstructor(Instructor instructor);

    void saveStudent(Student student);

    Student findStudentById(String id);

    List<Student> findAllStudents();

    int allocateWorkshopId();

    void saveWorkshop(Workshop workshop);

    Workshop findWorkshopById(Integer id);

    List<Workshop> findAllWorkshops();

    boolean isRegisteredWorkshop(Workshop workshop);

    int allocateTeamId();

    void saveTeam(Team team);

    Team findTeamById(Integer id);

    List<Team> findAllTeams();

    void assignStudentToTeam(String studentId, Integer teamId);

    Integer findTeamIdByStudentId(String studentId);

    boolean isStudentAssignedToTeam(String studentId);

    List<Student> findFreeStudents();
}
