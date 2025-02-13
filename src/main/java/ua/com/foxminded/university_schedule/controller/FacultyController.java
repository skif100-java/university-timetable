package ua.com.foxminded.university_schedule.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.service.FacultyService;

import java.util.List;

@Controller
@RequestMapping("/faculties")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping
    public String getAll(Model model) {
        List<FacultyDTO> faculties = facultyService.getAllAsDTOS();
        model.addAttribute("faculties", faculties);
        model.addAttribute("newFaculties", new FacultyDTO());
        return "faculties";
    }
}
