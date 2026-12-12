package patmal.workshops.student.impl.logic.manager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;

import jakarta.annotation.PostConstruct;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ExportManager {
    private static final Logger log = LoggerFactory.getLogger(ExportManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public ExportManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void init() {
        log.info("ExportManager initialized");
    }

    public void exportInstructorsDataToJson(File file) {
        List<Map<String, Object>> records = new ArrayList<>();
        for (Instructor instructor : repository.findAllInstructors()) {
            List<Map<String, Object>> instructorWorkshops = new ArrayList<>();
            for (Workshop workshop : instructor.getWorkshops()) {
                instructorWorkshops.add(workshopForInstructorJson(workshop));
            }
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("id", instructor.getId());
            record.put("name", instructor.getName());
            record.put("email", instructor.getEmail());
            record.put("workshops", instructorWorkshops);
            records.add(record);
        }
        writeJson(file, records);
        log.info("Exported instructors JSON to {}", file);
    }

    public void exportStudentsDataToJson(File file) {
        List<Map<String, Object>> records = new ArrayList<>();
        for (Student student : repository.findAllStudents()) {
            Team team = findTeamForStudent(student);
            Map<String, Object> record = studentJson(student);
            record.put("team", team == null ? null : teamSummaryJson(team));
            records.add(record);
        }
        writeJson(file, records);
        log.info("Exported students JSON to {}", file);
    }

    public void exportTeamsDataToJson(File file) {
        List<Map<String, Object>> records = new ArrayList<>();
        for (Team team : repository.findAllTeams()) {
            records.add(teamJson(team));
        }
        writeJson(file, records);
        log.info("Exported teams JSON to {}", file);
    }

    private Map<String, Object> workshopForInstructorJson(Workshop workshop) {
        List<Map<String, Object>> workshopTeams = new ArrayList<>();
        for (Team team : repository.findAllTeams()) {
            if (team.getWorkshop() == workshop) {
                Map<String, Object> teamRecord = new LinkedHashMap<>();
                teamRecord.put("id", team.getId());
                teamRecord.put("name", team.getName());
                List<Map<String, Object>> teamStudents = new ArrayList<>();
                for (Student student : team.getStudents()) {
                    teamStudents.add(studentJson(student));
                }
                teamRecord.put("students", teamStudents);
                workshopTeams.add(teamRecord);
            }
        }

        Map<String, Object> record = new LinkedHashMap<>();
        record.put("id", workshop.getId());
        record.put("name", workshop.getName());
        record.put("description", workshop.getDescription());
        record.put("teams", workshopTeams);
        return record;
    }

    private Map<String, Object> teamSummaryJson(Team team) {
        List<String> studentIds = new ArrayList<>();
        for (Student student : team.getStudents()) {
            studentIds.add(student.getId());
        }

        Map<String, Object> record = new LinkedHashMap<>();
        record.put("id", team.getId());
        record.put("name", team.getName());
        record.put("studentIds", studentIds);
        record.put("workshop", workshopJson(team.getWorkshop()));
        return record;
    }

    private Map<String, Object> teamJson(Team team) {
        List<Map<String, Object>> teamStudents = new ArrayList<>();
        for (Student student : team.getStudents()) {
            teamStudents.add(studentJson(student));
        }

        Map<String, Object> record = new LinkedHashMap<>();
        record.put("id", team.getId());
        record.put("name", team.getName());
        record.put("students", teamStudents);
        record.put("workshop", workshopJson(team.getWorkshop()));
        return record;
    }

    private static Map<String, Object> workshopJson(Workshop workshop) {
        Map<String, Object> record = new LinkedHashMap<>();
        if (workshop == null) {
            return record;
        }
        record.put("id", workshop.getId());
        record.put("name", workshop.getName());
        record.put("description", workshop.getDescription());
        Instructor instructor = workshop.getInstructor();
        record.put("instructor", instructor == null ? null : instructorJson(instructor));
        return record;
    }

    private static Map<String, Object> instructorJson(Instructor instructor) {
        Map<String, Object> record = new LinkedHashMap<>();
        record.put("id", instructor.getId());
        record.put("name", instructor.getName());
        record.put("email", instructor.getEmail());
        return record;
    }

    private static Map<String, Object> studentJson(Student student) {
        Map<String, Object> record = new LinkedHashMap<>();
        record.put("id", student.getId());
        record.put("name", student.getName());
        record.put("email", student.getEmail());
        return record;
    }

    private Team findTeamForStudent(Student student) {
        Integer teamId = repository.findTeamIdByStudentId(student.getId());
        return teamId == null ? null : repository.findTeamById(teamId);
    }

    private static void writeJson(File file, Object value) {
        try {
            Files.writeString(file.toPath(), toJson(value), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to export JSON to " + file, e);
        }
    }

    private static String toJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String) {
            return jsonString((String) value);
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        if (value instanceof Map<?, ?>) {
            List<String> fields = new ArrayList<>();
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                if (!(entry.getKey() instanceof String)) {
                    throw new IllegalArgumentException("JSON object keys must be strings");
                }
                fields.add(jsonString((String) entry.getKey()) + ":" + toJson(entry.getValue()));
            }
            return "{" + String.join(",", fields) + "}";
        }
        if (value instanceof Iterable<?>) {
            List<String> elements = new ArrayList<>();
            for (Object element : (Iterable<?>) value) {
                elements.add(toJson(element));
            }
            return "[" + String.join(",", elements) + "]";
        }
        throw new IllegalArgumentException("Unsupported JSON value type: "
                + value.getClass().getName());
    }

    private static String jsonString(String text) {
        StringBuilder escaped = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            switch (character) {
                case '"':
                    escaped.append("\\\"");
                    break;
                case '\\':
                    escaped.append("\\\\");
                    break;
                case '\b':
                    escaped.append("\\b");
                    break;
                case '\f':
                    escaped.append("\\f");
                    break;
                case '\n':
                    escaped.append("\\n");
                    break;
                case '\r':
                    escaped.append("\\r");
                    break;
                case '\t':
                    escaped.append("\\t");
                    break;
                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }
        return escaped.append('"').toString();
    }
}
