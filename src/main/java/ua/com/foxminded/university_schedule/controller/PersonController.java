package ua.com.foxminded.university_schedule.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.dto.UserRegisterDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

@Controller
@RequestMapping("/person")
public class PersonController {

    private static final String PERSONS_VIEW = "person";
    private static final String PERSON_DETAILS_VIEW = "person-details";
    private static final String EDIT_PROFILE_VIEW = "userEditProfile";
    private static final String CHANGE_PASSWORD_VIEW = "change-password";
    private static final String ADD_NEW_USER = "user-register";
    private static final String REDIRECT_CHANGE_PASSWORD = "redirect:/person/profile/change-password";

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PersonDTO> personsPage = personService.findAllAsDTO(pageable);

        model.addAttribute("persons", personsPage.getContent());
        model.addAttribute("totalPages", personsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);

        return PERSONS_VIEW;
    }

    @GetMapping("/profile")
    public String getProfile(@RequestParam(value = "id", required = false) Integer id,
                             @AuthenticationPrincipal CustomUserDetails userDetails,
                             Model model) {
        if (id == null) {
            id = userDetails.getPerson().getId();
        }
        PersonDTO personDTO = personService.findByIdAsDTO(id);
        model.addAttribute("personDetails", personDTO);
        return PERSON_DETAILS_VIEW;
    }

    @GetMapping("/profile/edit")
    public String editProfileForm(@RequestParam("id") int id,
                                  @AuthenticationPrincipal CustomUserDetails userDetails,
                                  Model model) {

        personService.checkEditAccess(id, userDetails);

        PersonDTO personDTO = personService.findByIdAsDTO(id);
        model.addAttribute("personDTO", personDTO);
        return EDIT_PROFILE_VIEW;
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("personDTO") PersonDTO personDTO, BindingResult result,
                                @AuthenticationPrincipal CustomUserDetails userDetails,
                                RedirectAttributes redirectAttributes){

        if (result.hasErrors()) {
            return EDIT_PROFILE_VIEW;
        }

        personService.checkEditAccess(personDTO.getId(), userDetails);

        personService.update(personDTO);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        redirectAttributes.addAttribute("id", personDTO.getId());
        return "redirect:/person/profile/edit";
    }

    @GetMapping("/profile/change-password")
    public String showChangePasswordForm(@RequestParam int id, Model model,
                                         @AuthenticationPrincipal CustomUserDetails userDetails) {
        personService.checkEditAccess(id, userDetails);
        model.addAttribute("personId", id);
        return CHANGE_PASSWORD_VIEW;
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@RequestParam("id") int id, @RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes,
                                 @AuthenticationPrincipal CustomUserDetails userDetails) {

        personService.checkEditAccess(id, userDetails);

        try {
            personService.changePassword(id, oldPassword, newPassword, confirmPassword);
            redirectAttributes.addFlashAttribute("success", "Password changed successfully");
            redirectAttributes.addAttribute("id", id);
            return REDIRECT_CHANGE_PASSWORD;
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addAttribute("id", id);
            return REDIRECT_CHANGE_PASSWORD;
        }
    }

    @GetMapping("/create")
    public String showCreateForm(Model model, UserRegisterDTO userRegisterDTO) {
        model.addAttribute("userRegisterDTO", userRegisterDTO);
        return ADD_NEW_USER;
    }

    @PostMapping("/create")
    public String createUser(@Valid @ModelAttribute("userRegisterDTO") UserRegisterDTO userRegisterDTO,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (bindingResult.hasErrors()) {
            return ADD_NEW_USER;
        }

        try {
            personService.save(userRegisterDTO);
            redirectAttributes.addFlashAttribute("success", "User created successfully!");
            return "redirect:/person/create";
        } catch (IllegalArgumentException | EntityAlreadyExistsException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/person/create";
        }
    }

}
