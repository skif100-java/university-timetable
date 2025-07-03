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
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.StudentService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@WithMockUser(authorities = {"ADMIN"})
@WebMvcTest(StudentController.class)
@Import(SecurityConfiguration.class)
class StudentControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private StudentService mockStudentService;

    @MockitoBean
    private GroupService groupService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAll_ShouldReturnStudentsView_WhenPageIsRequest() throws Exception {
        StudentDTO studentDTO1 = StudentDTO.builder()
                .firstName("Ken")
                .lastName("Tomas")
                .email("kentomas@email.com")
                .build();
        StudentDTO studentDTO2 = StudentDTO.builder()
                .firstName("Filip")
                .lastName("Melroy")
                .email("filipmelroy@email.com")
                .build();

        Pageable pageable = PageRequest.of(0, 5);

        when(mockStudentService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(studentDTO1, studentDTO2)));

        mockMvc.perform(get("/student")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("student"))
                .andExpect(model().attributeExists("students", "totalPages", "sizePage", "currentPage"))
                .andExpect(model().attribute("students", hasSize(2)));

    }

    @Test
    void getProfile_ShouldReturnDetailsView_WhenProfileIsGiven() throws Exception {
        int studentId = 34;
        GroupDTO groupDTO = GroupDTO.builder().name("TR=65").build();

        StudentDTO studentDTO = StudentDTO.builder()
                .id(34)
                .firstName("Ken")
                .lastName("Tomas")
                .email("kentomas@email.com")
                .groupDTO(groupDTO)
                .build();

        when(mockStudentService.findByIdAsDTO(studentId)).thenReturn(studentDTO);

        mockMvc.perform(get("/student/profile")
                        .param("id", String.valueOf(studentId)))
                .andExpect(status().isOk())
                .andExpect(view().name("student-details"))
                .andExpect(model().attributeExists("studentDetails"))
                .andExpect(model().attribute("studentDetails", studentDTO));

        verify(mockStudentService).findByIdAsDTO(studentId);
    }

    @Test
    @WithMockUser(authorities = {"TEACHER"})
    void getAll_ShouldGetForbidden_WhenUserHasRoleTeacher() throws Exception {

        mockMvc.perform(get("/student")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }
}