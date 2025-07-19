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
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.dto.StudentRegisterDTO;
import ua.com.foxminded.university_schedule.dto.form.GroupStudentForm;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.StudentService;

@Controller
@RequestMapping("/student")
public class StudentController {

    private static final String STUDENTS_VIEW = "student";
    private static final String STUDENT_DETAILS_VIEW = "student-details";
    private static final String STUDENT_CREATE = "student-create";
    private static final String CHANGE_STUDENT_GROUP = "change-student-group";
    private static final String VIEW_STUDENTS = "view-students";


    private final StudentService studentService;
    private final GroupService groupService;

    public StudentController(StudentService studentService, GroupService groupService) {
        this.studentService = studentService;
        this.groupService = groupService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<StudentDTO> studentsPage = studentService.findAllAsDTO(pageable);

        model.addAttribute("students", studentsPage.getContent());
        model.addAttribute("totalPages", studentsPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);

        return STUDENTS_VIEW;
    }

    @GetMapping("/profile")
    public String getProfile(Model model, int id) {
        StudentDTO studentDTO = studentService.findByIdAsDTO(id);
        model.addAttribute("studentDetails", studentDTO);
        return STUDENT_DETAILS_VIEW;
    }

    @GetMapping("/create")
    public String showCreateForm(Model model,
                                 @RequestParam(defaultValue = "0", name = "groupPage") int groupPage,
                                 @RequestParam(defaultValue = "2", name = "groupSize") int groupSize,
                                 StudentRegisterDTO studentRegisterDTO) {
        Pageable pageable = PageRequest.of(groupPage, groupSize);
        Page<GroupDTO> groupsDTOPage = groupService.findAllAsDTO(pageable);

        model.addAttribute("groupsDTOPage", groupsDTOPage.getContent());
        model.addAttribute("groupTotalPages", groupsDTOPage.getTotalPages());
        model.addAttribute("groupSizePage", groupSize);
        model.addAttribute("groupCurrentPage", groupPage);
        return STUDENT_CREATE;
    }

    @PostMapping("/create")
    public String createStudent(@Valid @ModelAttribute("studentRegisterDTO") StudentRegisterDTO studentRegisterDTO,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return STUDENT_CREATE;
        }
        studentService.saveNewStudent(studentRegisterDTO);
        redirectAttributes.addFlashAttribute("success", "Student created successfully!");
        return "redirect:/student/create";
    }

    @GetMapping("/profile/change-group")
    public String showGroupChangeForm(@RequestParam("id") int id, Model model,
                                      @RequestParam(defaultValue = "0", name = "groupPage") int groupPage,
                                      @RequestParam(defaultValue = "2", name = "groupSize") int groupSize,
                                      GroupStudentForm groupStudentForm) {
        StudentDTO studentDTO = studentService.findByIdAsDTO(id);
        Pageable groupPageable = PageRequest.of(groupPage, groupSize);
        Page<GroupDTO> groupsDTOPage = groupService.findAllAsDTO(groupPageable);

        model.addAttribute("studentDTO", studentDTO);

        model.addAttribute("groupsDTOPage", groupsDTOPage.getContent());
        model.addAttribute("groupTotalPages", groupsDTOPage.getTotalPages());
        model.addAttribute("groupSizePage", groupSize);
        model.addAttribute("groupCurrentPage", groupPage);

        return CHANGE_STUDENT_GROUP;
    }

    @PostMapping("/profile/change-group")
    public String changeGroupStudent(@Valid @ModelAttribute("groupStudentForm") GroupStudentForm groupStudentForm,
                                     RedirectAttributes redirectAttributes) {
        studentService.changeGroupStudent(groupStudentForm.getStudentId(), groupStudentForm.getGroupId());
        redirectAttributes.addFlashAttribute("success", "Student group changed.");
        redirectAttributes.addAttribute("id", groupStudentForm.getStudentId());
        return "redirect:/student/profile";
    }

    @GetMapping("/profile/view-students")
    public String showStudentsInGroup(@RequestParam("id") int id, Model model,
                                      RedirectAttributes redirectAttributes) {

        StudentDTO studentDTO = studentService.findByIdAsDTO(id);
        model.addAttribute("studentDTO", studentDTO);
        return VIEW_STUDENTS;
    }

    @PostMapping("/profile/delete")
    public String deleteById(@RequestParam ("id") int id, RedirectAttributes redirectAttributes) {
        studentService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Student deleted successfully!");
        return "redirect:/student";
    }

    @GetMapping("/schedule")
    public String viewLessonsStudent(Model model, int id) {
        StudentDTO studentDTO = studentService.findByIdAsDTO(id);
        model.addAttribute("studentDTO", studentDTO);
        return "student-schedule";
    }
}
