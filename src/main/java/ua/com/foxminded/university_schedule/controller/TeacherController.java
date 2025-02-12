package ua.com.foxminded.university_schedule.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.List;

@Controller
@RequestMapping("/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    @Autowired
    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }
    @GetMapping
    public String getAllAsDTO(Model model) {
        List<TeacherDTO> teachers = teacherService.findAllAsDTOS();
        model.addAttribute("teachers", teachers);
        model.addAttribute("newTeachers", new TeacherDTO());
        return "teachers";
    }

    @GetMapping("/getAll")
    public List<Teacher> getAll() {
        return teacherService.findAll();
    }

    @PostMapping("/id")
    public Teacher getTeacher(@RequestParam int id) {
        return teacherService.findById(id).get();
    }
}
