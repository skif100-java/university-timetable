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
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.service.CourseService;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.TeacherService;

@Controller
@RequestMapping("/course")
public class CourseController {

    private static final String COURSES_VIEW = "course";
    private static final String COURSE_DETAILS_VIEW = "course-details";
    private static final String EDIT_PROFILE_VIEW = "course-edit-profile";
    private static final String ADD_NEW_COURSE = "course-create";

    private final CourseService courseService;
    private final TeacherService teacherService;
    private final GroupService groupService;

    public CourseController(CourseService courseService, TeacherService teacherService, GroupService groupService) {
        this.courseService = courseService;
        this.teacherService = teacherService;
        this.groupService = groupService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CourseDTO> coursesPage = courseService.findAllAsDTO(pageable);

        model.addAttribute("courses", coursesPage.getContent());
        model.addAttribute("totalPages", coursesPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);

        return COURSES_VIEW;
    }

    @GetMapping("/profile")
    public String getProfile(@RequestParam int id,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             Model model) {
        Pageable pageable = PageRequest.of(page,size);
        Page<TeacherDTO> teachersDTOPage = teacherService.findAllAsDTO(pageable);
        Page<GroupDTO> groupsDTOPage = groupService.findAllAsDTO(pageable);
        CourseDTO courseDTO = courseService.findByIdAsDTO(id);
        model.addAttribute("courseDetails", courseDTO);
        model.addAttribute("teachersDTOPage", teachersDTOPage.getContent());
        model.addAttribute("groupsDTOPage", groupsDTOPage.getContent());
        return COURSE_DETAILS_VIEW;
    }

    @GetMapping("/profile/edit")
    public String editProfileForm(@RequestParam("id") int id, Model model) {
       CourseDTO courseDTO = courseService.findByIdAsDTO(id);
       model.addAttribute("courseDTO", courseDTO);
       return EDIT_PROFILE_VIEW;
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("courseDTO") CourseDTO courseDTO, BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return EDIT_PROFILE_VIEW;
        }

        courseService.update(courseDTO);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        redirectAttributes.addAttribute("id", courseDTO.getId());
        return "redirect:/course/profile";
    }

    @PostMapping("/profile/delete")
    public String deleteById(@RequestParam("id") int id,
                             RedirectAttributes redirectAttributes) {
        courseService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Course deleted successfully!");
        return "redirect:/course";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model, CourseDTO courseDTO) {
        model.addAttribute("courseDTO", courseDTO);
        return ADD_NEW_COURSE;
    }

    @PostMapping("/create")
    public String addNewCourse(@Valid @ModelAttribute("courseDTO") CourseDTO courseDTO, BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return ADD_NEW_COURSE;
        }
        courseService.saveNewCourse(courseDTO);
        redirectAttributes.addFlashAttribute("success", "Course added successfully!");
        return "redirect:/course";
    }

    @PostMapping("/profile/remove-teacher")
    public String removeTeacher(@RequestParam("courseId") int courseId,
                                @RequestParam("teacherId") int teacherId,
                                RedirectAttributes redirectAttributes) {
        courseService.removeTeacher(courseId, teacherId);
        redirectAttributes.addFlashAttribute("success", "Teacher removed successfully!");
        redirectAttributes.addAttribute("id", courseId);
        return "redirect:/course/profile";
    }

    @PostMapping("/profile/add-teacher")
    public String addTeacher(@RequestParam("courseId") int courseId,
                             @RequestParam("teacherId") int teacherId,
                             RedirectAttributes redirectAttributes) {
        courseService.addTeacher(courseId, teacherId);
        redirectAttributes.addFlashAttribute("success", "Teacher added successfully!");
        redirectAttributes.addAttribute("id", courseId);
        return "redirect:/course/profile";
    }

    @PostMapping("/profile/remove-group")
    public String removeGroup(@RequestParam("courseId") int courseId,
                                @RequestParam("groupId") int groupId,
                                RedirectAttributes redirectAttributes) {
        courseService.removeGroup(courseId, groupId);
        redirectAttributes.addFlashAttribute("success", "Group removed successfully!");
        redirectAttributes.addAttribute("id", courseId);
        return "redirect:/course/profile";
    }

    @PostMapping("/profile/add-group")
    public String addGroup(@RequestParam("courseId") int courseId,
                             @RequestParam("groupId") int groupId,
                             RedirectAttributes redirectAttributes) {
        courseService.addGroup(courseId, groupId);
        redirectAttributes.addFlashAttribute("success", "Group added successfully!");
        redirectAttributes.addAttribute("id", courseId);
        return "redirect:/course/profile";
    }
}
