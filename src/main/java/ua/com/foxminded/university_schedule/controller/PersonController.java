package ua.com.foxminded.university_schedule.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.PersonService;

import java.util.List;

@Controller
@RequestMapping("/persons")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping
    public String getPersons(Model model) {
        List<PersonDTO> personDTOS = personService.findAllAsDTO();
        model.addAttribute("persons", personDTOS);
        model.addAttribute("newPerson", new PersonDTO());
        return "persons";
    }
}
