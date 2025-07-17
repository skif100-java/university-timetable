package ua.com.foxminded.university_schedule.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.com.foxminded.university_schedule.config.SecurityConfiguration;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.dto.form.ClassroomDtoForm;
import ua.com.foxminded.university_schedule.service.ClassroomService;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.PersonService;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser(authorities = {"ADMIN"})
@WebMvcTest(ClassroomController.class)
@Import(SecurityConfiguration.class)
class ClassroomControllerTest {

    @MockitoBean
    private ClassroomService mockClassroomService;

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private ClassroomDtoForm classroomDtoForm;

    @MockitoBean
    private GroupService groupService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAll_ShouldReturnClassroomsView_WhenPageIsRequest() throws Exception {
        ClassroomDTO classroomDTO1 = ClassroomDTO.builder().name("B404").floor(4).build();
        ClassroomDTO classroomDTO2 = ClassroomDTO.builder().name("A109").floor(1).build();
        Pageable pageable = PageRequest.of(0, 5);

        when(mockClassroomService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(classroomDTO1, classroomDTO2)));

        mockMvc.perform(get("/classroom")
                .param("page", "0")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("classroom"))
                .andExpect(model().attributeExists("classrooms", "totalPages", "sizePage", "currentPage"))
                .andExpect(model().attribute("classrooms", hasSize(2)));

    }

    @Test
    void getProfile_ShouldReturnDetailsView_WhenProfileIsGiven() throws Exception {
        int classroomId = 4;
        CourseDTO course1 = CourseDTO.builder().name("Computer Science").build();
        CourseDTO course2 = CourseDTO.builder().name("Physics").build();
        LessonDTO lesson1 = LessonDTO.builder().typeLesson("LECTURE").courseDTO(course1).build();
        LessonDTO lesson2 = LessonDTO.builder().typeLesson("LAB").courseDTO(course2).build();

        List<LessonDTO> lessonsDTO = Arrays.asList(lesson1, lesson2);
        ClassroomDTO classroomDTO = ClassroomDTO.builder().id(4).name("B404").floor(4).lessonsDTO(lessonsDTO).build();

        when(mockClassroomService.findByIdAsDTO(classroomId)).thenReturn(classroomDTO);

        mockMvc.perform(get("/classroom/profile")
                .param("id", String.valueOf(classroomId)))
                .andExpect(status().isOk())
                .andExpect(view().name("classroom-details"))
                .andExpect(model().attributeExists("classroomDetails"))
                .andExpect(model().attribute("classroomDetails", classroomDTO));

        verify(mockClassroomService).findByIdAsDTO(classroomId);
    }

    @Test
    void showCreateForm_ShouldGetCreateForm_WhenAllDataCorrect() throws Exception {
        mockMvc.perform(get("/classroom/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("classroom-create"))
                .andExpect(model().attributeExists("classroomDtoForm"));
    }

    @Test
    void createNewClassroom_ShouldGetRedirectToClassrooms_WhenAllDataCorrect() throws Exception {
        mockMvc.perform(post("/classroom/create")
                        .with(csrf())
                        .param("name", "D123")
                        .param("floor", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/classroom"));
    }

    @Test
    void updateProfile_ShouldGetRedirectToProfile_WhenAllDataCorrect() throws Exception {
        int classroomId = 4;
        mockMvc.perform(post("/classroom/profile/edit")
                        .with(csrf())
                        .param("id", String.valueOf(classroomId))
                        .param("name", "D123")
                        .param("floor", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/classroom/profile?id=4"));
    }

    @Test
    @WithMockUser(authorities = {"TEACHER"})
    void getAll_ShouldGetForbidden_WhenUserAuthoritiesAsTeacher() throws Exception {
        mockMvc.perform(get("/classroom")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"TEACHER", "STUDENT", "STUFF"})
    void deleteById_ShouldGetForbidden_WhenUserNotAuthoritiesAsAdmin() throws Exception {
        mockMvc.perform(get("/classroom/profile/delete")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"TEACHER", "STUDENT", "STUFF"})
    void updateProfile_ShouldGetForbidden_WhenUserNotAuthoritiesAsAdmin() throws Exception {
        mockMvc.perform(get("/classroom/profile/edit")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void getAll_ShouldGetForbidden_WhenUserAuthoritiesAsStudent() throws Exception {
        mockMvc.perform(get("/classroom")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAnonymousUser
    void getAll_ShouldRedirectToLogin_WhenNoUserAuthenticated() throws Exception {
        mockMvc.perform(get("/classroom")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }
}