package ua.com.foxminded.university_schedule.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/person")
public class PersonController {

    @GetMapping("/person")
    public String test(Model model) {
        model.addAttribute("value", "Hello World!");
        return "person";
    }
}
