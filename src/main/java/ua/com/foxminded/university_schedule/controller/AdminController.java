package ua.com.foxminded.university_schedule.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.AuthenticationUpdateService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final String ADMIN_PROFILE_VIEW = "adminProfile";
    private static final String EDIT_PROFILE_VIEW = "userEditProfile";
    private static final String ADMIN_DASHBOARD_VIEW = "adminDashboard";

    private final PersonService personService;
    private final AuthenticationUpdateService authenticationUpdateService;

    public AdminController(PersonService personService, AuthenticationUpdateService authenticationUpdateService) {
        this.personService = personService;
        this.authenticationUpdateService = authenticationUpdateService;
    }


    @GetMapping("/profile")
    public String showProfile(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        PersonDTO personDTO = personService.findByIdAsDTO(userDetails.getId());
        model.addAttribute("currentUser", personDTO);
        return ADMIN_PROFILE_VIEW;
    }

    @GetMapping("/profile/edit")
    public String editProfileForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        PersonDTO personDTO = mapToDTO(userDetails);
        model.addAttribute("personDTO", personDTO);
        return EDIT_PROFILE_VIEW;
    }

   @PostMapping("/profile/edit")
   public String updateProfilePerson(@ModelAttribute ("personDTO") @Valid PersonDTO personDTO,
                                        BindingResult result,
                                     @AuthenticationPrincipal CustomUserDetails userDetails,
                                    HttpServletRequest request){
    if (result.hasErrors()) {
        return EDIT_PROFILE_VIEW;
    }
        if (!userDetails.getPerson().getId().equals(personDTO.getId())) {
            throw new AccessDeniedException("You are not allowed to edit another user's profile.");
        }
    personService.update(personDTO);
        authenticationUpdateService.updateAuthentication(userDetails, personDTO, request);
    return "redirect:/admin/profile";
   }

   @GetMapping("/dashboard")
   public String showAdminDashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model){
        PersonDTO personDTO = personService.findByEmailAsDTO(userDetails.getUsername());
        model.addAttribute("personDTO", personDTO);
        return ADMIN_DASHBOARD_VIEW;
   }

    @GetMapping
    public String redirectToDashboard() {
        return "redirect:/admin/dashboard";
    }

    private PersonDTO mapToDTO(CustomUserDetails userDetails) {
        return PersonDTO.builder()
                .id(userDetails.getPerson().getId())
                .firstName(userDetails.getFirstName())
                .lastName(userDetails.getLastName())
                .email(userDetails.getUsername())
                .build();
    }
}
