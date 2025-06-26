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
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.dto.form.GroupCourseForm;
import ua.com.foxminded.university_schedule.dto.form.GroupStudentForm;
import ua.com.foxminded.university_schedule.service.CourseService;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.StudentService;

@Controller
@RequestMapping("/group")
public class GroupController {

    private static final String GROUPS_VIEW = "group";
    private static final String GROUP_DETAILS_VIEW = "group-details";
    private static final String EDIT_PROFILE_VIEW = "group-edit-profile";
    private static final String ADD_NEW_GROUP = "group-create";



    private final GroupService groupService;
    private final CourseService courseService;
    private final StudentService studentService;

    public GroupController(GroupService groupService, CourseService courseService, StudentService studentService) {
        this.groupService = groupService;
        this.courseService = courseService;
        this.studentService = studentService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GroupDTO> groupsPage = groupService.findAllAsDTO(pageable);

        model.addAttribute("groups", groupsPage.getContent());
        model.addAttribute("totalPages", groupsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return GROUPS_VIEW;
    }

    @GetMapping("/profile")
    public String getProfile(Model model,
                             @RequestParam int id,
                             @RequestParam(defaultValue = "0", name = "coursePage") int coursePage,
                             @RequestParam(defaultValue = "5", name = "courseSize") int courseSize,
                             @RequestParam(defaultValue = "0", name = "studentPage") int studentPage,
                             @RequestParam(defaultValue = "5", name = "studentSize") int studentSize) {

        Pageable coursePageable = PageRequest.of(coursePage, courseSize);
        Pageable studentPageable = PageRequest.of(studentPage, studentSize);

        Page<CourseDTO> coursesDTOPage = courseService.findAllAsDTO(coursePageable);
        Page<StudentDTO> studentsDTOPage = studentService.findAllAsDTO(studentPageable);

        GroupDTO groupDTO = groupService.findByIdAsDTO(id);
        model.addAttribute("groupDetails", groupDTO);

        model.addAttribute("coursesDTOPage", coursesDTOPage.getContent());
        model.addAttribute("courseTotalPages", coursesDTOPage.getTotalPages());
        model.addAttribute("courseSizePage", courseSize);
        model.addAttribute("courseCurrentPage", coursePage);

        model.addAttribute("studentsDTOPage", studentsDTOPage.getContent());
        model.addAttribute("studentTotalPages", studentsDTOPage.getTotalPages());
        model.addAttribute("studentSizePage", studentSize);
        model.addAttribute("studentCurrentPage", studentPage);
        return GROUP_DETAILS_VIEW;
    }

    @GetMapping("/profile/edit")
    public String editProfileForm(@RequestParam("id") int id, Model model) {
        GroupDTO groupDTO = groupService.findByIdAsDTO(id);
        model.addAttribute("groupDTO", groupDTO);
        return EDIT_PROFILE_VIEW;
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("groupDTO") GroupDTO groupDTO,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return EDIT_PROFILE_VIEW;
        }
        groupService.update(groupDTO);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        redirectAttributes.addAttribute("id", groupDTO.getId());
        return "redirect:/group/profile";
    }

    @PostMapping("/profile/delete")
    public String deleteById(@RequestParam("id") int id, RedirectAttributes redirectAttributes) {
        groupService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Group deleted successfully!");
        redirectAttributes.addAttribute("id", id);
        return "redirect:/group";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model, GroupDTO groupDTO) {
        model.addAttribute("groupDTO", groupDTO);
        return ADD_NEW_GROUP;
    }

    @PostMapping("/create")
    public String addNewGroup(@Valid @ModelAttribute("groupDTO") GroupDTO groupDTO, BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return ADD_NEW_GROUP;
        }
        groupService.saveNewGroup(groupDTO);
        redirectAttributes.addFlashAttribute("success", "Group added successfully!");
        return "redirect:/group";
    }

    @PostMapping("/profile/add-course")
    public String addCourseToGroup(@Valid @ModelAttribute GroupCourseForm groupCourseForm,
                                   RedirectAttributes redirectAttributes) {
        groupService.aadCourseToGroup(groupCourseForm.getGroupId(), groupCourseForm.getCourseId());
        redirectAttributes.addFlashAttribute("success", "Course added successfully!");
        redirectAttributes.addAttribute("id", groupCourseForm.getGroupId());
        return "redirect:/group/profile";
    }

    @PostMapping("profile/remove-course")
    public String removeCourseFroGroup(@Valid @ModelAttribute GroupCourseForm groupCourseForm,
                                       RedirectAttributes redirectAttributes) {
        groupService.removeCourseFromGroup(groupCourseForm.getGroupId(), groupCourseForm.getCourseId());
        redirectAttributes.addFlashAttribute("success", "Course removed successfully!");
        redirectAttributes.addAttribute("id", groupCourseForm.getGroupId());
        return "redirect:/group/profile";
    }

    @PostMapping("profile/add-student")
    public String addStudentToGroup(@Valid @ModelAttribute GroupStudentForm groupStudentForm,
                                    RedirectAttributes redirectAttributes) {
        groupService.addStudentByIdOrEmail(groupStudentForm);
        redirectAttributes.addFlashAttribute("success", "Student added successfully!");
        redirectAttributes.addAttribute("id", groupStudentForm.getGroupId());
        return "redirect:/group/profile";
    }

    @PostMapping("profile/remove-student")
    public String removeStudentFromGroup(@Valid @ModelAttribute GroupStudentForm groupStudentForm,
                                    RedirectAttributes redirectAttributes) {
        groupService.removeStudentFromGroup(groupStudentForm.getGroupId(), groupStudentForm.getStudentId());
        redirectAttributes.addFlashAttribute("success", "Student removed successfully!");
        redirectAttributes.addAttribute("id", groupStudentForm.getGroupId());
        return "redirect:/group/profile";
    }
}
