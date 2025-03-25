package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.service.StudentService;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<StudentDTO> studentsPage = studentService.findAllAsDTO(pageable);
        model.addAttribute("students", studentsPage.getContent());
        model.addAttribute("totalPages", studentsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return "student";
    }

    @GetMapping("/get")
    public String getId(Model model, int id){
        StudentDTO studentDTO = studentService.findByIdAsDTO(id);

        Map<String, Object> studentDetails = new LinkedHashMap<>();
        studentDetails.put("First Name", studentDTO.getFirstName());
        studentDetails.put("Last Name", studentDTO.getLastName());
        studentDetails.put("Email", studentDTO.getEmail());
        studentDetails.put("Group", studentDTO.getGroupDTO().getName());

        model.addAttribute("studentDetails", studentDetails);
        model.addAttribute("backUrl", "/student");

        return "student-details";
    }
}
