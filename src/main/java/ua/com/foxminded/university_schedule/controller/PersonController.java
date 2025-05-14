package ua.com.foxminded.university_schedule.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

@Controller
@RequestMapping("/person")
public class PersonController {

    private static final String PERSONS_VIEW = "person";
    private static final String PERSON_DETAILS_VIEW = "person-details";
    private static final String EDIT_PROFILE_VIEW = "userEditProfile";

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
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

       checkEditAccess(id, userDetails);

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

        checkEditAccess(personDTO.getId(), userDetails);

        personService.update(personDTO);
        redirectAttributes.addAttribute("id", personDTO.getId());
        return "redirect:/person/profile";
    }

    private void checkEditAccess(int id, CustomUserDetails userDetails) {

        boolean ifSelf = userDetails.getPerson().getId().equals(id);
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"));

        if (!ifSelf && !isAdmin) {
            throw new AccessDeniedException("You are not allowed to edit another user's profile.");
        }
    }
}
