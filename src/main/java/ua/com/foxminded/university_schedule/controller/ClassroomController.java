package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.model.Classroom;
import ua.com.foxminded.university_schedule.service.ClassroomService;

import java.util.Optional;

@Controller
@RequestMapping("/classroom")
public class ClassroomController {

    private final ClassroomService classroomService;

    public ClassroomController(ClassroomService classroomService) {
        this.classroomService = classroomService;
    }

    @GetMapping
    String getClassrooms(Model model, @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ClassroomDTO> classroomsPage = classroomService.findAllAsDTO(pageable);
        model.addAttribute("classrooms", classroomsPage.getContent());
        model.addAttribute("totalPages", classroomsPage.getTotalPages());
        model.addAttribute("pageSize", size);
        model.addAttribute("currentPage", page);
        return "classroom";
    }


    @PostMapping("/add")
    public String addClassroom(@ModelAttribute ClassroomDTO classroomDTO) {
        classroomService.save(Classroom.builder()
                .roomNumber(classroomDTO.getRoomNumber())
                .floor(classroomDTO.getFloor())
                .build());
        return "redirect:/classroom";
    }

    @GetMapping("/get")
    public String getId(Model model, @RequestParam int id) {
        Optional<ClassroomDTO> classroom = classroomService.findByIdAsDTO(id);
        model.addAttribute("classrooms", classroom.get());
        return "classroom";
    }

    @DeleteMapping("/delete")
    public void delete(@RequestParam int id) {
        classroomService.delete(id);
    }
}
