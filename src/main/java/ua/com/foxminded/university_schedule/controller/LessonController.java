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
import ua.com.foxminded.university_schedule.dto.*;
import ua.com.foxminded.university_schedule.service.*;

@Controller
@RequestMapping("/lesson")
public class LessonController {

    private static final String LESSONS_VIEW = "lesson";
    private static final String LESSON_DETAILS_VIEW = "lesson-details";
    private static final String LESSON_EDIT = "lesson-edit";
    private static final String LESSON_CREATE_VIEW = "lesson-create";



    private final LessonService lessonService;
    private final CourseService courseService;
    private final TeacherService teacherService;
    private final ClassroomService classroomService;
    private final GroupService groupService;

    public LessonController(LessonService lessonService, CourseService courseService, TeacherService teacherService, ClassroomService classroomService, GroupService groupService) {
        this.lessonService = lessonService;
        this.courseService = courseService;
        this.teacherService = teacherService;
        this.classroomService = classroomService;
        this.groupService = groupService;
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
        return LESSONS_VIEW;
    }

    @GetMapping("/profile")
    public String getProfile(Model model, int id) {
        LessonDTO lessonDTO = lessonService.findByIdAsDTO(id);
        model.addAttribute("lessonDetails", lessonDTO);
        return LESSON_DETAILS_VIEW;
    }

    @GetMapping("/create")
    public String showCreateForm(Model model, LessonDTO lessonDTO,
                                 @RequestParam(defaultValue = "0", name = "coursePage") int coursePage,
                                 @RequestParam(defaultValue = "5", name = "courseSize") int courseSize,
                                 @RequestParam(defaultValue = "0", name = "teacherPage") int teacherPage,
                                 @RequestParam(defaultValue = "5", name = "teacherSize") int teacherSize,
                                 @RequestParam(defaultValue = "0", name = "classroomPage") int classroomPage,
                                 @RequestParam(defaultValue = "5", name = "classroomSize") int classroomSize,
                                 @RequestParam(defaultValue = "0", name = "groupPage") int groupPage,
                                 @RequestParam(defaultValue = "5", name = "groupSize") int groupSize) {

        Pageable coursePageable = PageRequest.of(coursePage, courseSize);
        Page<CourseDTO> coursesPage = courseService.findAllAsDTO(coursePageable);

        Pageable teacherPageable = PageRequest.of(teacherPage, teacherSize);
        Page<TeacherDTO> teachersPage = teacherService.findAllAsDTO(teacherPageable);

        Pageable classroomPageable = PageRequest.of(classroomPage, classroomSize);
        Page<ClassroomDTO> classroomsPage = classroomService.findAllAsDTO(classroomPageable);

        Pageable groupPageable = PageRequest.of(groupPage, groupSize);
        Page<GroupDTO> groupsPage = groupService.findAllAsDTO(groupPageable);

        model.addAttribute("teachers", teachersPage.getContent());
        model.addAttribute("courses", coursesPage.getContent());
        model.addAttribute("classrooms", classroomsPage.getContent());
        model.addAttribute("groups", groupsPage.getContent());
        return LESSON_CREATE_VIEW;
    }

    @PostMapping("/create")
    public String createNewLesson(@Valid @ModelAttribute("lessonDTO") LessonDTO lessonDTO,
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return LESSON_CREATE_VIEW;
        }
        lessonService.save(lessonDTO);
        redirectAttributes.addFlashAttribute("success", "Lesson created successful.");
        return "redirect:/lesson";
    }

    @GetMapping("/profile/edit")
    public String showUpdateForm(@RequestParam("id") int id, Model model,
                                 @RequestParam(defaultValue = "0", name = "coursePage") int coursePage,
                                 @RequestParam(defaultValue = "5", name = "courseSize") int courseSize,
                                 @RequestParam(defaultValue = "0", name = "teacherPage") int teacherPage,
                                 @RequestParam(defaultValue = "5", name = "teacherSize") int teacherSize,
                                 @RequestParam(defaultValue = "0", name = "classroomPage") int classroomPage,
                                 @RequestParam(defaultValue = "5", name = "classroomSize") int classroomSize,
                                 @RequestParam(defaultValue = "0", name = "groupPage") int groupPage,
                                 @RequestParam(defaultValue = "5", name = "groupSize") int groupSize) {

        Pageable coursePageable = PageRequest.of(coursePage, courseSize);
        Page<CourseDTO> coursesPage = courseService.findAllAsDTO(coursePageable);

        Pageable teacherPageable = PageRequest.of(teacherPage, teacherSize);
        Page<TeacherDTO> teachersPage = teacherService.findAllAsDTO(teacherPageable);

        Pageable classroomPageable = PageRequest.of(classroomPage, classroomSize);
        Page<ClassroomDTO> classroomsPage = classroomService.findAllAsDTO(classroomPageable);

        Pageable groupPageable = PageRequest.of(groupPage, groupSize);
        Page<GroupDTO> groupsPage = groupService.findAllAsDTO(groupPageable);

        LessonDTO lessonDTO = lessonService.findByIdAsDTO(id);

        model.addAttribute("lessonDTO", lessonDTO);
        model.addAttribute("teachers", teachersPage.getContent());
        model.addAttribute("courses", coursesPage.getContent());
        model.addAttribute("classrooms", classroomsPage.getContent());
        model.addAttribute("groups", groupsPage.getContent());

        return LESSON_EDIT;
    }

    @PostMapping("/profile/edit")
    public String updateLesson(@Valid @ModelAttribute("lessonDTO") LessonDTO lessonDTO,
                                BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return LESSON_EDIT;
        }
        lessonService.update(lessonDTO);
        redirectAttributes.addFlashAttribute("success", "Lesson updated successful!");
        redirectAttributes.addAttribute("id", lessonDTO.getId());
        return "redirect:/lesson/profile";
    }

    @PostMapping("/profile/delete")
    public String deleteById(@RequestParam("id") int id, RedirectAttributes redirectAttributes) {
        lessonService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Lesson deleted successful.");
        return "redirect:/lesson";
    }
}
