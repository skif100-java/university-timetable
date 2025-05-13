package ua.com.foxminded.university_schedule.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.PersonService;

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
    public String get(Model model, int id) {
        PersonDTO personDTO = personService.findByIdAsDTO(id);
        model.addAttribute("personDetails", personDTO);
        return PERSON_DETAILS_VIEW;
    }

    @GetMapping("/profile/edit")
    public String editProfileForm(@RequestParam("id") int id, Model model) {
        PersonDTO personDTO = personService.findByIdAsDTO(id);
        model.addAttribute("personDTO", personDTO);
        return EDIT_PROFILE_VIEW;
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("personDTO") PersonDTO personDTO, BindingResult result,
                                RedirectAttributes redirectAttributes){

        if (result.hasErrors()) {
            return EDIT_PROFILE_VIEW;
        }
        personService.update(personDTO);
        redirectAttributes.addAttribute("id", personDTO.getId());
        return "redirect:/person/profile";
    }
}
