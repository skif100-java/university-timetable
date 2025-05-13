package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.service.ClassroomService;


@Controller
@RequestMapping("/classroom")
public class ClassroomController {

    private static final String CLASSROOM_VIEW = "classroom";
    private static final String CLASSROOM_DETAILS_VIEW = "classroom-details";

    private final ClassroomService classroomService;

    public ClassroomController(ClassroomService classroomService) {
        this.classroomService = classroomService;
    }

    @GetMapping
    String getAll(Model model,
                  @RequestParam(defaultValue = "0") int page,
                  @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ClassroomDTO> classroomsPage = classroomService.findAllAsDTO(pageable);

        model.addAttribute("classrooms", classroomsPage.getContent());
        model.addAttribute("totalPages", classroomsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);

        return CLASSROOM_VIEW;
    }

    @PostMapping("/add")
    public String add(@ModelAttribute ClassroomDTO classroomDTO) {
        classroomService.save(ClassroomDTO.builder()
                .name(classroomDTO.getName())
                .floor(classroomDTO.getFloor())
                .build());
        return "redirect:/classroom";
    }

    @GetMapping("/get")
    public String getId(Model model, @RequestParam int id) {
        ClassroomDTO classroomDTO = classroomService.findByIdAsDTO(id);
        model.addAttribute("classroomDetails", classroomDTO);
        return CLASSROOM_DETAILS_VIEW;
    }

    @DeleteMapping("/delete")
    public String delete(@RequestParam int id) {
        classroomService.deleteById(id);
        return "redirect:/classroom";
    }
}
