package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.service.LessonService;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/lesson")
public class LessonController {

    private static final String FIELD = "field";
    private static final String TRUE = "true";
    private static final String PARENT = "parent";

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LessonDTO> lessonsPage = lessonService.findAllAsDTO(pageable);

        Map<String, Map<String, String>> columns = getLessonColumnDefinitions();

        model.addAttribute("title", "Lesson");
        model.addAttribute("columns", columns);
        model.addAttribute("lessons", lessonsPage.getContent());
        model.addAttribute("totalPages", lessonsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return "lesson";
    }

    @GetMapping("/get")
    public String get(Model model, int id) {
        LessonDTO lessonDTO = lessonService.findByIdAsDTO(id);
        String groupNames = collectGroupName(lessonDTO.getGroupsDTO());

        Map<String, Object> lessonDetails = new LinkedHashMap<>();
        lessonDetails.put("Type Lesson", lessonDTO.getTypeLesson());
        lessonDetails.put("Start Time", lessonDTO.getStartTime());
        lessonDetails.put("End Time", lessonDTO.getEndTime());
        lessonDetails.put("Teacher", lessonDTO.getPersonDTO().getFirstName() + " " + lessonDTO.getPersonDTO().getLastName());
        lessonDetails.put("Classroom", lessonDTO.getClassroomDTO().getName());
        lessonDetails.put("Course", lessonDTO.getCourseDTO().getName());
        lessonDetails.put("Groups", groupNames);

        model.addAttribute("lessonDetails", lessonDetails);
        model.addAttribute("backUrl", "/lesson");
        return "lesson-details";
    }

    private String collectGroupName(List<GroupDTO> groupDTOs) {
        return groupDTOs.stream()
                .map(GroupDTO::getName)
                .reduce((g1, g2) -> g1 + ", " + g2)
                .orElse("No group");
    }

    private Map<String, Map<String, String>> getLessonColumnDefinitions() {
        Map<String, Map<String, String>> columns = new LinkedHashMap<>();

        Map<String, String> lessonTypeProps = new HashMap<>();
        lessonTypeProps.put(FIELD, "typeLesson");
        lessonTypeProps.put("isLink", TRUE);
        columns.put("Lesson Type", lessonTypeProps);

        Map<String, String> startTimeProps = new HashMap<>();
        startTimeProps.put(FIELD, "startTime");
        startTimeProps.put("isDate", TRUE);
        startTimeProps.put("format", "dd.MM.yyyy. HH.mm");
        columns.put("Start Time", startTimeProps);

        Map<String, String> endTimeProps = new HashMap<>();
        endTimeProps.put(FIELD, "endTime");
        endTimeProps.put("isDate", TRUE);
        endTimeProps.put("format", "dd.MM.yyyy. HH.mm");
        columns.put("End Time", endTimeProps);

        Map<String, String> teacherProps = new HashMap<>();
        teacherProps.put(PARENT, "personDTO");
        teacherProps.put("method", "getFullName");
        teacherProps.put("isNestedMethod", TRUE);
        columns.put("Teacher", teacherProps);

        Map<String, String> roomNameProps = new HashMap<>();
        roomNameProps.put(PARENT, "classroomDTO");
        roomNameProps.put(FIELD, "name");
        roomNameProps.put("isNested", TRUE);
        columns.put("Room", roomNameProps);

        Map<String, String> groupsProps = new HashMap<>();
        groupsProps.put(FIELD, "groupsDTO");
        groupsProps.put("listField", "name");
        groupsProps.put("isList", TRUE);
        columns.put("Groups", groupsProps);

        Map<String, String> courseProps = new HashMap<>();
        courseProps.put(PARENT, "courseDTO");
        courseProps.put(FIELD, "name");
        courseProps.put("isNested", TRUE);
        columns.put("Course", courseProps);

        return columns;
    }
}
