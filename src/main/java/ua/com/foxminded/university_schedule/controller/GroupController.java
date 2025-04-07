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
import ua.com.foxminded.university_schedule.service.GroupService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


@Controller
@RequestMapping("/group")
public class GroupController {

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
        model.addAttribute("groups", groupsPage.getContent());
        model.addAttribute("totalPages", groupsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return "group";
    }

    @GetMapping("/get")
    public String get(Model model, int id) {
        GroupDTO groupDTO = groupService.findByIdAsDTO(id);
        String courseNames = collectCourseNames(groupDTO.getCoursesDTO());

        Map<String, Object> groupDetails = new LinkedHashMap<>();
        groupDetails.put("Name", groupDTO.getName());
        groupDetails.put("Courses", courseNames);

        model.addAttribute("groupDetails", groupDetails);
        model.addAttribute("backUrl", "/group");
        return "group-details";
    }

    private String collectCourseNames(List<CourseDTO> courseDTOs) {
        return courseDTOs.stream()
                .map(CourseDTO::getName)
                .reduce((c1, c2) -> c1 + ", " + c2)
                .orElse("No course");
    }
}
