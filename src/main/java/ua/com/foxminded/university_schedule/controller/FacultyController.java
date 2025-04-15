package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.service.FacultyService;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/faculty")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FacultyDTO> facultiesPage = facultyService.findAllAsDTO(pageable);

        Map<String, Map<String, String>> columns = getFacultyColumnDefinitions();

        model.addAttribute("title", "Faculty");
        model.addAttribute("columns", columns);
        model.addAttribute("faculties", facultiesPage.getContent());
        model.addAttribute("totalPages", facultiesPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return "faculty";
    }

    @GetMapping("/get")
    public String get(Model model, int id) {
        FacultyDTO facultyDTO = facultyService.findByIdAsDTO(id);
        String groupsName = listGroupsName(facultyDTO.getGroupsDTO());

        Map<String, Object> facultyDetails = new LinkedHashMap<>();
        facultyDetails.put("Name", facultyDTO.getName());
        facultyDetails.put("Groups Name", groupsName);

        model.addAttribute("facultyDetails", facultyDetails);
        model.addAttribute("backUrl", "/faculty");
        return "faculty-details";
    }

    private String listGroupsName(List<GroupDTO> groupDTOS) {
        return groupDTOS.stream()
                .map(GroupDTO::getName)
                .reduce((g1, g2) -> g1 + ", " + g2)
                .orElse("No Group");
    }

    private Map<String, Map<String, String>> getFacultyColumnDefinitions() {
        Map<String, Map<String, String>> columns = new LinkedHashMap<>();

        Map<String, String> facultyNameProps = new HashMap<>();
        facultyNameProps.put("field", "name");
        facultyNameProps.put("isLink", "true");
        columns.put("Faculty Name", facultyNameProps);

        Map<String, String> groupsNameProps = new HashMap<>();
        groupsNameProps.put("field", "groupsDTO");
        groupsNameProps.put("listField", "name");
        groupsNameProps.put("isList", "true");
        columns.put("Groups Name", groupsNameProps);
        return columns;
    }
}
