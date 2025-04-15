package ua.com.foxminded.university_schedule.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.service.ClassroomService;

import java.util.*;

@Controller
@RequestMapping("/classroom")
public class ClassroomController {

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

        Map<String, Map<String, String>> columns = getClassroomColumnDefinitions();

        model.addAttribute("title", "Classroom");
        model.addAttribute("columns", columns);
        model.addAttribute("classrooms", classroomsPage.getContent());
        model.addAttribute("totalPages", classroomsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);

        return "classroom";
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
        String lessonsType = listLessonsType(classroomDTO.getLessonsDTO());

        Map<String, Object> classroomDetails = new LinkedHashMap<>();
        classroomDetails.put("Classroom Name", classroomDTO.getName());
        classroomDetails.put("Floor", classroomDTO.getFloor());
        classroomDetails.put("Lessons", lessonsType);

        model.addAttribute("classroomDetails", classroomDetails);
        model.addAttribute("backUrl", "/classroom");
        return "classroom-details";
    }

    @DeleteMapping("/delete")
    public void delete(@RequestParam int id) {
        classroomService.deleteById(id);
    }

    private String listLessonsType(List<LessonDTO> lessonDTOs) {
        return lessonDTOs.stream()
                .map(LessonDTO::getTypeLesson)
                .reduce((l1, l2) -> l1 + ", " + l2)
                .orElse("No Lesson");
    }

    private Map<String, Map<String, String>> getClassroomColumnDefinitions() {
        Map<String, Map<String, String>> columns = new LinkedHashMap<>();

        Map<String, String> roomNameProps = new HashMap<>();
        roomNameProps.put("field", "name");
        roomNameProps.put("isLink", "true");
        columns.put("Room Name", roomNameProps);

        Map<String, String> roomFloorProps = new HashMap<>();
        roomFloorProps.put("field", "floor");
        columns.put("Floor", roomFloorProps);
        return columns;
    }
}
