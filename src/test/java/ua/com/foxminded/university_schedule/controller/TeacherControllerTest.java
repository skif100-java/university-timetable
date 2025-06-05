package ua.com.foxminded.university_schedule.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.com.foxminded.university_schedule.config.SecurityConfiguration;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@WithMockUser(authorities = {"ADMIN", "TEACHER"})
@WebMvcTest(TeacherController.class)
@Import(SecurityConfiguration.class)
class TeacherControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private TeacherService mockTeacherService;

    @Autowired
    private MockMvc mockMvc;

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
    void getId_ShouldReturnDetailsView_WhenIdIsGiven() throws Exception {
        int teacherId = 5;
        CourseDTO courseDTO = CourseDTO.builder().name("Computer Science").build();
        LessonDTO lessonDTO1 = LessonDTO.builder().typeLesson("LAB").build();
        LessonDTO lessonDTO2 = LessonDTO.builder().typeLesson("LECTURE").build();

        TeacherDTO teacherDTO = TeacherDTO.builder()
                .id(5)
                .firstName("Nik")
                .lastName("Key")
                .email("nikkey@email.com")
                .degree("Professor")
                .coursesDTO(List.of(courseDTO))
                .lessonsDTO(List.of(lessonDTO1, lessonDTO2))
                .build();

        when(mockTeacherService.findByIdAsDTO(teacherId)).thenReturn(teacherDTO);

        mockMvc.perform(get("/teacher/get")
                        .param("id", String.valueOf(teacherId)))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher-details"))
                .andExpect(model().attributeExists("teacherDetails"))
                .andExpect(model().attribute("teacherDetails", teacherDTO));

        verify(mockTeacherService).findByIdAsDTO(teacherId);
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void getAll_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {

        mockMvc.perform(get("/teacher")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}