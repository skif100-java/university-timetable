package ua.com.foxminded.university_schedule.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final PersonService personService;

    public GlobalControllerAdvice(PersonService personService) {
        this.personService = personService;
    }

    @ModelAttribute
    public void addUserToModel(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        if (userDetails != null) {
            PersonDTO currentUser = personService.findByIdAsDTO(userDetails.getId());
            model.addAttribute("currentUser", currentUser);
        }
    }
}
