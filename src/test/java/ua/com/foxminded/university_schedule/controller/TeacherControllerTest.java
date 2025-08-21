package ua.com.foxminded.university_schedule.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ua.com.foxminded.university_schedule.config.SecurityConfiguration;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.dto.TeacherRegisterDTO;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.model.enums.Role;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.LessonService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.TeacherService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@WithMockUser(authorities = {"ADMIN"})
@WebMvcTest(TeacherController.class)
@Import(SecurityConfiguration.class)
class TeacherControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private TeacherService mockTeacherService;

    @MockitoBean
    private LessonService lessonService;

    @MockitoBean
    private GroupService groupService;

    private CustomUserDetails customUserDetails;
    private Authentication auth;
    private TeacherDTO teacherDTO;
    private Teacher teacher;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        teacher = new Teacher();
        teacher.setId(45);
        teacher.setFirstName("Kell");
        teacher.setLastName("Boil");
        teacher.setEmail("kellboil@exampel.com");
        teacher.setDegree("Doctor of Science");
        teacher.setRole(Role.valueOf("TEACHER"));

        teacherDTO = new TeacherDTO();
        teacherDTO.setId(45);
        teacherDTO.setFirstName("Kell");
        teacherDTO.setLastName("Boil");
        teacherDTO.setEmail("kellboil@exampel.com");
        teacherDTO.setDegree("Doctor of Science");
        teacherDTO.setRole("TEACHER");

        customUserDetails = new CustomUserDetails(teacher);
        auth = new UsernamePasswordAuthenticationToken(customUserDetails,
                customUserDetails.getPassword(),
                customUserDetails.getAuthorities());
    }

    @Test
    void getAll_ShouldReturnTeachersView_WhenPageIsRequest() throws Exception {
        TeacherDTO teacherDTO1 = TeacherDTO.builder().firstName("Met").lastName("Plane").email("metplane@email.com").build();
        TeacherDTO teacherDTO2 = TeacherDTO.builder().firstName("Nik").lastName("Key").email("nikkey@email.com").build();

        Pageable pageable = PageRequest.of(0, 10);

        when(mockTeacherService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(teacherDTO1, teacherDTO2)));

        mockMvc.perform(get("/teacher")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher"))
                .andExpect(model().attributeExists("teachers", "totalPages", "sizePage", "currentPage"))
                .andExpect(model().attribute("teachers", hasSize(2)));
    }

    @Test
    void getProfile_ShouldReturnDetailsView_WhenProfileIsGiven() throws Exception {
        int teacherId = 5;
        CourseDTO courseDTO = CourseDTO.builder().name("Computer Science").build();
        LessonDTO lessonDTO1 = LessonDTO.builder().typeLesson("LAB").build();
        LessonDTO lessonDTO2 = LessonDTO.builder().typeLesson("LECTURE").build();
        teacherDTO.setCoursesDTO(List.of(courseDTO));
        teacherDTO.setLessonsDTO(List.of(lessonDTO1, lessonDTO2));

        when(mockTeacherService.findByIdAsDTO(teacherId)).thenReturn(teacherDTO);

        mockMvc.perform(get("/teacher/profile")
                        .param("id", String.valueOf(teacherId)))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher-details"))
                .andExpect(model().attributeExists("teacherDetails"))
                .andExpect(model().attribute("teacherDetails", teacherDTO));

        verify(mockTeacherService).findByIdAsDTO(teacherId);
    }

    @Test
    void showUpdateForm_ShouldGetUpdateProfileForm_WhenUserHasAccess() throws Exception {
        int teacherId = 45;


        when(mockTeacherService.findByIdAsDTO(teacherId)).thenReturn(teacherDTO);
        mockMvc.perform(get("/teacher/profile/edit")
                .param("id", String.valueOf(teacherId))
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher-edit"))
                .andExpect(model().attributeExists("teacherDTO"))
                .andExpect(model().attribute("teacherDTO", teacherDTO));

        verify(mockPersonService).checkEditAccess((teacherDTO.getId()), customUserDetails);
        verify(mockTeacherService).findByIdAsDTO(teacherId);
    }

    @Test
    void editProfileForm_ShouldGetForbidden_WhenUserHasNotAccess() throws Exception {
        int teacherId = 65;

        doThrow(new AccessDeniedException("You are not allowed to edit another user's profile."))
                .when(mockPersonService).checkEditAccess(teacherId, customUserDetails);
        mockMvc.perform(get("/teacher/profile/edit")
                        .with(authentication(auth))
                .param("id", String.valueOf(teacherId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateTeacherProfile_ShouldGetRedirect_WhenAllDataCorrect() throws Exception {
        int teacherId = 45;


        MockHttpServletRequestBuilder requestBuilder = post("/teacher/profile/edit")
                .param("id", String.valueOf(teacherId))
                .flashAttr("teacherDTO", teacherDTO)
                .with(csrf())
                .with(authentication(auth));

        mockMvc.perform(requestBuilder)
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/profile?id=45"));
    }

    @Test
    void showCreateForm_ShouldGetViewFormCreate_WhenUserHasAccess() throws Exception {
        mockMvc.perform(get("/teacher/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher-create"))
                .andExpect(model().attributeExists("teacherRegisterDTO"));
    }

    @Test
    void showCreateForm_ShouldRedirectToTeachers_WhenAllDataCorrect() throws Exception {
        TeacherRegisterDTO newTeacher = new TeacherRegisterDTO();
        newTeacher.setFirstName("Kell");
        newTeacher.setLastName("Boil");
        newTeacher.setEmail("kellboil@exampel.com");
        newTeacher.setDegree("Doctor of Science");
        newTeacher.setRole("TEACHER");
        newTeacher.setPassword("1234");
        newTeacher.setConfirmPassword("1234");

        mockMvc.perform(post("/teacher/create")
                .flashAttr("teacherRegisterDTO", newTeacher)
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher"));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN", "TEACHER"})
    void showTeacherCourses_ShouldViewCourse_WhenUserHasAccess() throws Exception {
        int teacherId = 45;

        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setName("Computer Science");
        courseDTO.setDescription("The study of algorithms, computing systems, and data processing");
        teacherDTO.setCoursesDTO(Arrays.asList(courseDTO));

        when(mockTeacherService.findByIdAsDTO(teacherId)).thenReturn(teacherDTO);

        mockMvc.perform(get("/teacher/profile/view-courses")
                .with(csrf())
                .param("id", String.valueOf(teacherId)))
                .andExpect(status().isOk())
                .andExpect(view().name("view-courses"))
                .andExpect(model().attributeExists("teacherDTO"))
                .andExpect(model().attribute("teacherDTO", teacherDTO));
    }

    @Test
    void deleteById_ShouldRedirectToTeacherPage_WhenIdCorrect() throws Exception {
        int teacherId = 3;

        mockMvc.perform(post("/teacher/profile/delete")
                        .param("id", String.valueOf(teacherId))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher"))
                .andExpect(flash().attribute("success", "Teacher deleted successfully!"));
    }

    @Test
    @WithMockUser(authorities = {"STUDENT", "STUFF", "TEACHER"})
    void createNewTeacher_ShouldGetForbidden_WhenUserHasNotRoleAdmin() throws Exception {
        mockMvc.perform(get("/teacher/create")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT", "STUFF", "TEACHER"})
    void deleteById_ShouldGetForbidden_WhenUserHasNotRoleAdmin() throws Exception {
        mockMvc.perform(get("/teacher/profile/delete")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT", "STUFF"})
    void getProfile_ShouldGetForbidden_WhenUserHasNotRoleAdminOrTeacher() throws Exception {
        mockMvc.perform(get("/teacher/profile")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void getAll_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(get("/teacher")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN", "STUFF", "STUDENT"})
    void viewLessonsTeacher_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(get("/teacher/schedule")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN", "STUFF", "STUDENT"})
    void viewDaySchedule_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(get("/teacher/day-schedule")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}