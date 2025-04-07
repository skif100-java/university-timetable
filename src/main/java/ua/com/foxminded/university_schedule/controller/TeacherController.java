package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TeacherDTO> teachersPage = teacherService.findAllAsDTO(pageable);
        model.addAttribute("teachers", teachersPage.getContent());
        model.addAttribute("totalPages", teachersPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return "teacher";
    }

    @GetMapping("/get")
    public String getId(Model model, @RequestParam int id) {
        TeacherDTO teacherDTO = teacherService.findByIdAsDTO(id);
        String courseNames = collectCourseNames(teacherDTO.getCoursesDTO());
        String typeLessons = collectTypeLessons(teacherDTO.getLessonsDTO());

        Map<String, Object> teacherDetails = new LinkedHashMap<>();
        teacherDetails.put("First Name", teacherDTO.getFirstName());
        teacherDetails.put("Last Name", teacherDTO.getLastName());
        teacherDetails.put("Emails", teacherDTO.getEmail());
        teacherDetails.put("Degree", teacherDTO.getDegree());
        teacherDetails.put("Courses", courseNames);
        teacherDetails.put("Type Lessons", typeLessons);

        model.addAttribute("teacherDetails", teacherDetails);
        model.addAttribute("backUrl", "/teacher");

        return "teacher-details";
    }

    private String collectCourseNames(List<CourseDTO> courseDTOs) {
        return courseDTOs.stream()
                .map(CourseDTO::getName)
                .reduce((c1, c2) -> c1 + ", " + c2)
                .orElse("No course");
    }

    private String collectTypeLessons(List<LessonDTO> lessonDTOs) {
        return lessonDTOs.stream()
                .map(LessonDTO::getTypeLesson)
                .reduce((c1, c2) -> c1 + ", " + c2)
                .orElse("No course");
    }
}
