package ua.com.foxminded.university_schedule.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.com.foxminded.university_schedule.dto.LessonsDTO;
import ua.com.foxminded.university_schedule.service.LessonService;

import java.util.List;

@Controller
@RequestMapping("/lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public String getAllLessons(Model model) {
        List<LessonsDTO> lessons = lessonService.getAllLessonsDTO();
        model.addAttribute("lessons", lessons);
        model.addAttribute("newLessons", new LessonsDTO());
        return "lessons";
    }
}
