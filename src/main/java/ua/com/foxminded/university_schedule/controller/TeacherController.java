package ua.com.foxminded.university_schedule.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.dto.TeacherRegisterDTO;
import ua.com.foxminded.university_schedule.service.LessonService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.TeacherService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private static final String TEACHERS_VIEW = "teacher";
    private static final String TEACHER_DETAILS_VIEW = "teacher-details";
    private static final String VIEW_COURSES = "view-courses";
    private static final String TEACHER_CREATE = "teacher-create";
    private static final String TEACHER_EDIT_PROFILE = "teacher-edit";

    private final TeacherService teacherService;
    private final PersonService personService;
    private final LessonService lessonService;

    public TeacherController(TeacherService teacherService, PersonService personService, LessonService lessonService) {
        this.teacherService = teacherService;
        this.personService = personService;
        this.lessonService = lessonService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TeacherDTO> teachersPage = teacherService.findAllAsDTO(pageable);

        model.addAttribute("teachers", teachersPage.getContent());
        model.addAttribute("totalPages", teachersPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);

        return TEACHERS_VIEW;
    }

    @GetMapping("/profile")
    public String getProfile(Model model, @RequestParam int id) {
        TeacherDTO teacherDTO = teacherService.findByIdAsDTO(id);
        model.addAttribute("teacherDetails", teacherDTO);
        return TEACHER_DETAILS_VIEW;
    }

    @GetMapping("/profile/edit")
    public String showUpdateForm(@RequestParam("id") int id, Model model,
                                 @AuthenticationPrincipal CustomUserDetails userDetails) {
        personService.checkEditAccess(id, userDetails);
        TeacherDTO teacherDTO = teacherService.findByIdAsDTO(id);
        model.addAttribute("teacherDTO", teacherDTO);
        return TEACHER_EDIT_PROFILE;
    }

    @PostMapping("/profile/edit")
    public String updateTeacherProfile(@Valid @ModelAttribute("teacherDTO") TeacherDTO teacherDTO,
                                       @AuthenticationPrincipal CustomUserDetails userDetails,
                                       RedirectAttributes redirectAttributes,
                                       BindingResult result) {
        if (result.hasErrors()) {
            return TEACHER_EDIT_PROFILE;
        }
        personService.checkEditAccess(teacherDTO.getId(), userDetails);
        teacherService.update(teacherDTO);
        redirectAttributes.addFlashAttribute("success", "Teacher profile updated!");
        redirectAttributes.addAttribute("id", teacherDTO.getId());
        return "redirect:/teacher/profile";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model, TeacherRegisterDTO teacherRegisterDTO) {
        model.addAttribute("teacherRegisterDTO", teacherRegisterDTO);
        return TEACHER_CREATE;
    }

    @PostMapping("/create")
    public String createNewTeacher(@Valid @ModelAttribute("teacherRegisterDTO") TeacherRegisterDTO teacherRegisterDTO,
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return TEACHER_CREATE;
        }
        teacherService.saveNewTeacher(teacherRegisterDTO);
        redirectAttributes.addFlashAttribute("success", "Teacher created!");
        return "redirect:/teacher";
    }

    @GetMapping("/profile/view-courses")
    public String showTeacherCourses(@RequestParam("id") int id, Model model,
                                      RedirectAttributes redirectAttributes) {

        TeacherDTO teacherDTO = teacherService.findByIdAsDTO(id);
        model.addAttribute("teacherDTO", teacherDTO);
        return VIEW_COURSES;
    }

    @PostMapping("/profile/delete")
    public String deleteById(@RequestParam ("id") int id, RedirectAttributes redirectAttributes) {
        teacherService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Teacher deleted successfully!");
        return "redirect:/teacher";
    }

    @GetMapping("/schedule")
    public String viewLessonsTeacher(Model model, int id) {
        TeacherDTO teacherDTO = teacherService.findByIdAsDTO(id);
        model.addAttribute("teacherDTO", teacherDTO);
        return "teacher-schedule";
    }

    @GetMapping("/day-schedule")
    public String viewDaySchedule(Model model, int id,
                                  @RequestParam(required = false) String date) {
        TeacherDTO teacherDTO = teacherService.findByIdAsDTO(id);

        LocalDate targetDate = Optional.ofNullable(date)
                .filter(s -> !s.isEmpty())
                .map(LocalDate::parse)
                .orElse(LocalDate.now());

        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(LocalTime.MAX);

        List<LessonDTO> lessonsDTO = lessonService.getScheduleBetween(startOfDay, endOfDay);
        Map<String, Object> dailySchedule = lessonService.getDailySchedule(lessonsDTO);

        model.addAttribute("teacherDTO", teacherDTO);
        model.addAttribute("dailySchedule", dailySchedule);
        model.addAttribute("currentDate", targetDate);
        model.addAttribute("formattedDate",targetDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        model.addAttribute("dayOfWeek", getDayOfWeek(targetDate.getDayOfWeek()));

        return "day-schedule-teacher";
    }

    private String getDayOfWeek(DayOfWeek dayOfWeek) {
        return dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }
}
