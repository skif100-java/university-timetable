package ua.com.foxminded.university_schedule.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.model.Classroom;
import ua.com.foxminded.university_schedule.service.ClassroomService;

import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/classroom")
public class ClassroomController {

    private final ClassroomService classroomService;

    @Autowired
    public ClassroomController(ClassroomService classroomService) {
        this.classroomService = classroomService;
    }

    @GetMapping
    String getClassrooms(Model model) {
        List<ClassroomDTO> classrooms = classroomService.findAllAsDTO();
        model.addAttribute("classrooms", classrooms);
        model.addAttribute("newClassroom", new ClassroomDTO());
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
        Optional<Classroom> classroom = classroomService.findByIdAsDTO(id);
        model.addAttribute("classrooms", classroom.get());
        return "classroom";
    }

    @DeleteMapping("/delete")
    public void delete(@RequestParam int id) {
        classroomService.delete(id);
    }
}
