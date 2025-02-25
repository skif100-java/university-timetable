package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.Optional;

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
                         @RequestParam(defaultValue = "1") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TeacherDTO> teachersPage = teacherService.findAllAsDTOS(pageable);
        model.addAttribute("teachers", teachersPage.getContent());
        model.addAttribute("totalPages", teachersPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return "teacher";
    }

    @GetMapping("/id")
    public String getId(Model model, @RequestParam int id) {
        Optional<TeacherDTO> teacher = teacherService.findByIdAsDTO(id);
        model.addAttribute("teacher", teacher.get());
        return "teacher-details";
    }
}
