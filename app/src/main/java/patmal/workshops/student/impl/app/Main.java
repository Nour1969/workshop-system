package patmal.workshops.student.impl.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.config.WorkshopConfig;

import java.io.File;
import java.util.Collections;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(WorkshopConfig.class)) {
            WorkshopSystem system = context.getBean(WorkshopSystem.class);
            log.info("Started WorkshopSystem demo");

            Instructor instructor = system.createInstructor(
                    "I-001", "Alex Morgan", "alex.morgan@example.com");
            Student student = system.createStudent(
                    "S-001", "Jamie Lee", "jamie.lee@example.com");
            Workshop workshop = system.createWorkshop(
                    "Java Basics", "An introduction to Java programming.");

            system.associateWorkshopWithInstructor(instructor, workshop);
            Team team = system.createTeam("Java Learners", workshop,
                    Collections.singletonList(student.getId()));

            System.out.println("Instructor: " + instructor.getName()
                    + " (" + instructor.getEmail() + ")");
            System.out.println("Student: " + student.getName()
                    + " (" + student.getEmail() + ")");
            System.out.println("Workshop: " + workshop.getName()
                    + " - " + workshop.getDescription());
            System.out.println("Workshop instructor: "
                    + workshop.getInstructor().getName());
            System.out.println("Student team: " + team.getName()
                    + " (workshop: " + team.getWorkshop().getName() + ")");

            File instructorsFile = new File("instructors.json");
            File studentsFile = new File("students.json");
            File teamsFile = new File("teams.json");
            system.exportInstructorsDataToJson(instructorsFile);
            system.exportStudentsDataToJson(studentsFile);
            system.exportTeamsDataToJson(teamsFile);
            log.info("Exported demo data to {}, {}, {}",
                    instructorsFile.getAbsolutePath(),
                    studentsFile.getAbsolutePath(),
                    teamsFile.getAbsolutePath());
        }
    }
}
