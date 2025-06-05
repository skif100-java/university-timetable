package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.service.TeacherService;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private static final String TEACHERS_VIEW = "teacher";
    private static final String TEACHER_DETAILS_VIEW = "teacher-details";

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

        return TEACHERS_VIEW;
    }

    @GetMapping("/get")
    public String getId(Model model, @RequestParam int id) {
        TeacherDTO teacherDTO = teacherService.findByIdAsDTO(id);
        model.addAttribute("teacherDetails", teacherDTO);
        return TEACHER_DETAILS_VIEW;
    }
}
