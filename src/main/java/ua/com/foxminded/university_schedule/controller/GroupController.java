package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.GroupService;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


@Controller
@RequestMapping("/group")
public class GroupController {

    private static final String FIELD = "field";
    private static final String TRUE = "true";

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GroupDTO> groupsPage = groupService.findAllAsDTO(pageable);

        Map<String, Map<String, String>> columns = getGroupColumnDefinitions();

        model.addAttribute("title", "Group");
        model.addAttribute("columns", columns);
        model.addAttribute("groups", groupsPage.getContent());
        model.addAttribute("totalPages", groupsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return "group";
    }

    @GetMapping("/get")
    public String get(Model model, int id) {
        GroupDTO groupDTO = groupService.findByIdAsDTO(id);
        String coursesName = collectCoursesName(groupDTO.getCoursesDTO());
        String studentsName = collectStudentsName(groupDTO.getPersonsDTO());

        Map<String, Object> groupDetails = new LinkedHashMap<>();
        groupDetails.put("Name", groupDTO.getName());
        groupDetails.put("Courses", coursesName);
        groupDetails.put("Students", studentsName);

        model.addAttribute("groupDetails", groupDetails);
        model.addAttribute("backUrl", "/group");
        return "group-details";
    }

    private String collectCoursesName(List<CourseDTO> courseDTOs) {
        return courseDTOs.stream()
                .map(CourseDTO::getName)
                .reduce((c1, c2) -> c1 + ", " + c2)
                .orElse("No course");
    }

    private String collectStudentsName(List<PersonDTO> personsDTO) {
        return personsDTO.stream()
                .map(PersonDTO::getFullName)
                .reduce((p1, p2) -> p1 + ", " + p2)
                .orElse("No student");
    }

    private Map<String, Map<String, String>> getGroupColumnDefinitions() {
        Map<String, Map<String, String>> columns = new LinkedHashMap<>();

        Map<String, String> groupNameProps = new HashMap<>();
        groupNameProps.put(FIELD, "name");
        groupNameProps.put("isLink", "true");
        columns.put("Group Name", groupNameProps);

        Map<String, String> coursesNameProps = new HashMap<>();
        coursesNameProps.put(FIELD, "coursesDTO");
        coursesNameProps.put("listField", "name");
        coursesNameProps.put("isList", TRUE);
        columns.put("Course Name", coursesNameProps);

        Map<String, String> studentsNameProps = new HashMap<>();
        studentsNameProps.put(FIELD, "personsDTO");
        studentsNameProps.put("field1", "firstName");
        studentsNameProps.put("field2", "lastName");
        studentsNameProps.put("isListConcat", TRUE);
        columns.put("Students", studentsNameProps);
        return columns;
    }
}
