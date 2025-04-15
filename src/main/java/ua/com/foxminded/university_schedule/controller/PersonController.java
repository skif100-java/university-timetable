package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.PersonService;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/person")
public class PersonController {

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

        Map<String, Map<String, String>> columns = getPersonColumnDefinitions();

        model.addAttribute("title", "Person");
        model.addAttribute("columns", columns);
        model.addAttribute("persons", personsPage.getContent());
        model.addAttribute("totalPages", personsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);

        return "person";
    }

    @GetMapping("/get")
    public String get(Model model, int id) {
        PersonDTO personDTO = personService.findByIdAsDTO(id);

        Map<String, Object> personDetails = new LinkedHashMap<>();
        personDetails.put("First Name", personDTO.getFirstName());
        personDetails.put("Last Name", personDTO.getLastName());
        personDetails.put("Email", personDTO.getEmail());

        model.addAttribute("personDetails", personDetails);
        model.addAttribute("backUrl", "/person");

        return "person-details";
    }

    private Map<String, Map<String, String>> getPersonColumnDefinitions() {
        Map<String, Map<String, String>> columns = new LinkedHashMap<>();

        Map<String, String> fullNameProps = new HashMap<>();
        fullNameProps.put("field1", "firstName");
        fullNameProps.put("field2", "lastName");
        fullNameProps.put("isConcat", "true");
        columns.put("Full Name", fullNameProps);

        Map<String, String> emailProps = new HashMap<>();
        emailProps.put("field", "email");
        emailProps.put("isLink", "true");
        columns.put("Email", emailProps);

        return columns;
    }
}
