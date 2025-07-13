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
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.dto.form.ClassroomDtoForm;
import ua.com.foxminded.university_schedule.service.ClassroomService;


@Controller
@RequestMapping("/classroom")
public class ClassroomController {

    private static final String CLASSROOM_VIEW = "classroom";
    private static final String CLASSROOM_DETAILS_VIEW = "classroom-details";
    private static final String CLASSROOM_CREATE_VIEW = "classroom-create";
    private static final String CLASSROOM_UPDATE_VIEW = "classroom-edit-profile";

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

    @GetMapping("/create")
    public String showCreateForm(Model model, ClassroomDtoForm classroomDtoForm) {
        model.addAttribute("classroomDtoForm", classroomDtoForm);
        return CLASSROOM_CREATE_VIEW;
    }

    @PostMapping("/create")
    public String createNewClassroom(@Valid @ModelAttribute("classroomDtoForm") ClassroomDtoForm classroomDtoForm,
                                     BindingResult result,
                                     RedirectAttributes redirectAttributes) {
       if (result.hasErrors()) {
           return CLASSROOM_CREATE_VIEW;
       }
       classroomService.saveNewClassroom(classroomDtoForm);
       redirectAttributes.addFlashAttribute("success", "Classroom created successful.");
        return "redirect:/classroom";
    }

    @GetMapping("/profile")
    public String getProfile(Model model, @RequestParam int id) {
        ClassroomDTO classroomDTO = classroomService.findByIdAsDTO(id);
        model.addAttribute("classroomDetails", classroomDTO);
        return CLASSROOM_DETAILS_VIEW;
    }

    @GetMapping("/profile/edit")
    public String showUpdateForm(@RequestParam("id") int id, Model model) {
        ClassroomDTO classroomDTO = classroomService.findByIdAsDTO(id);
        model.addAttribute("classroomDTO", classroomDTO);
        return CLASSROOM_UPDATE_VIEW;
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("classroomDtoForm") ClassroomDtoForm classroomDtoForm,
                                BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return CLASSROOM_UPDATE_VIEW;
        }
        classroomService.update(classroomDtoForm);
        redirectAttributes.addFlashAttribute("success", "Classroom updated successful!");
        redirectAttributes.addAttribute("id", classroomDtoForm.getId());
        return "redirect:/classroom/profile";
    }

    @PostMapping("/profile/delete")
    public String deleteById(@RequestParam("id") int id, RedirectAttributes redirectAttributes) {
        classroomService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Classroom deleted successful.");
        return "redirect:/classroom";
    }
}

// можливо відобразити список уроків
//перейти до факультету