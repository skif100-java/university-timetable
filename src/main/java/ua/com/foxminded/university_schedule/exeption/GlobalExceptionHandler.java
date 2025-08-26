package ua.com.foxminded.university_schedule.exeption;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PasswordChangeException.class)
    public String handleIllegalArgument(PasswordChangeException exception,
                                        RedirectAttributes redirectAttributes,
                                        HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        redirectAttributes.addAttribute("id", request.getParameter("id"));
        return "redirect:/person/change-password";
    }

    @ExceptionHandler({UserRegistrationException.class, EntityAlreadyExistsException.class})
    public String handleRegistrationException(Exception exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/person/create";
    }

    @ExceptionHandler(CourseExistsException.class)
    public String registrationException(CourseExistsException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/course/create";
    }

    @ExceptionHandler(DuplicateTeacherInCourseException.class)
    public String addedTeacherToCourseException(DuplicateTeacherInCourseException exception, RedirectAttributes redirectAttributes,
                                                HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        redirectAttributes.addAttribute("id", request.getParameter("courseId"));
        return "redirect:/course/profile";
    }

    @ExceptionHandler(DuplicateGroupInCourseException.class)
    public String addedGroupToCourseException(DuplicateGroupInCourseException exception, RedirectAttributes redirectAttributes,
                                              HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        redirectAttributes.addAttribute("id", request.getParameter("courseId"));
        return "redirect:/course/profile";
    }

    @ExceptionHandler(GroupExistsException.class)
    public String groupExistsException(GroupExistsException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/group/create";
    }

    @ExceptionHandler(DuplicateCourseInGroupException.class)
    public String addedCourseToGroupException(DuplicateCourseInGroupException exception, RedirectAttributes redirectAttributes,
                                              HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        redirectAttributes.addAttribute("id", request.getParameter("groupId"));
        return "redirect:/group/profile";
    }

    @ExceptionHandler(DuplicateStudentInGroupException.class)
    public String addingStudentToGroupException(DuplicateStudentInGroupException exception, RedirectAttributes redirectAttributes,
                                                HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        redirectAttributes.addAttribute("id", request.getParameter("groupId"));
        return "redirect:/group/profile";
    }

    @ExceptionHandler(StudentNotFoundException.class)
    public String notFoundException(StudentNotFoundException exception, RedirectAttributes redirectAttributes,
                                    HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", "Student not found.");
        redirectAttributes.addAttribute("id", request.getParameter("groupId"));
        return "redirect:/group/profile";
    }

    @ExceptionHandler(DuplicateStudentException.class)
    public String studentAlreadyExists(DuplicateStudentException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/student/create";
    }

    @ExceptionHandler(DuplicateTeacherException.class)
    public String teacherAlreadyExists(DuplicateTeacherException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/teacher/create";
    }

    @ExceptionHandler(DuplicateClassroomException.class)
    public String classroomAlreadyExists(DuplicateClassroomException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/classroom/create";
    }

    @ExceptionHandler(DuplicateGroupInFacultyException.class)
    public String addedGroupToFacultyException(DuplicateGroupInFacultyException exception, RedirectAttributes redirectAttributes,
                                                HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        redirectAttributes.addAttribute("id", request.getParameter("facultyId"));
        return "redirect:/faculty/profile";
    }

    @ExceptionHandler(FacultyExistsException.class)
    public String registrationFacultyException(FacultyExistsException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/faculty/create";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied() {
        return "error/403";
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public String handleNotFound() {
        return "error/404";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralError() {
        return "error/general";
    }
}
