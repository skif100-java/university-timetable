package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.service.LessonService;

@Controller
@RequestMapping("/lesson")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LessonDTO> lessonsPage = lessonService.findAllAsDTO(pageable);

        model.addAttribute("lessons", lessonsPage.getContent());
        model.addAttribute("totalPages", lessonsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return "lesson";
    }

    @GetMapping("/get")
    public String get(Model model, int id) {
        LessonDTO lessonDTO = lessonService.findByIdAsDTO(id);
        model.addAttribute("lessonDetails", lessonDTO);
        return "lesson-details";
    }
}
