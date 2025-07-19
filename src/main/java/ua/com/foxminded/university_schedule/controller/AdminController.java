package ua.com.foxminded.university_schedule.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;


@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final String ADMIN_DASHBOARD_VIEW = "adminDashboard";

    private final PersonService personService;

    public AdminController(PersonService personService) {
        this.personService = personService;
    }


   @GetMapping("/dashboard")
   public String showAdminDashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        PersonDTO personDTO = personService.findByEmailAsDTO(userDetails.getUsername());
        model.addAttribute("personDTO", personDTO);
        return ADMIN_DASHBOARD_VIEW;
   }
}

// потрібно створити пошук персон