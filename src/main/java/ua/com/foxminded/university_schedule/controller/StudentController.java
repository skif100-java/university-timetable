package ua.com.foxminded.university_schedule.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.service.StudentService;

import java.util.List;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String getAllAsDTOS(Model model) {
        List<StudentDTO> students = studentService.getAllStudentsDTO();
        model.addAttribute("students", students);
        model.addAttribute("newStudents", new StudentDTO());
        return "students";
    }
}
