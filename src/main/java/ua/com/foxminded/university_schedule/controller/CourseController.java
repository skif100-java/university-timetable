package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.service.CourseService;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/course")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CourseDTO> coursesPage = courseService.findAllAsDTO(pageable);
        model.addAttribute("courses", coursesPage.getContent());
        model.addAttribute("totalPages", coursesPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return "course";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute  CourseDTO courseDTO) {
        courseService.save(CourseDTO.builder()
                .name(courseDTO.getName())
                .description(courseDTO.getDescription())
                .build());
        return "redirect:/course";
    }

    @GetMapping("/get")
    public String getId(Model model, @RequestParam int id) {
        CourseDTO courseDTO = courseService.findByIdAsDTO(id);

        Map<String, Object> courseDetails = new LinkedHashMap<>();
        courseDetails.put("Course Name", courseDTO.getName());
        courseDetails.put("Course Description", courseDTO.getDescription());

        model.addAttribute("courseDetails", courseDetails);
        model.addAttribute("backUrl", "/course");
        return "course-details";
    }


    @DeleteMapping("/delete")
    public void deleteById(@RequestParam int id) {
        courseService.deleteById(id);
    }
}
