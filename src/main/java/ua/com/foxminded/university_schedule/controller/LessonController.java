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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/lesson")
public class LessonController {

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
}
