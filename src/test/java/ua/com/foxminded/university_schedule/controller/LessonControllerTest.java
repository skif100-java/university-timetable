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
import ua.com.foxminded.university_schedule.dto.*;
import ua.com.foxminded.university_schedule.service.LessonService;
import ua.com.foxminded.university_schedule.service.PersonService;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@WithMockUser(authorities = {"ADMIN"})
@WebMvcTest(LessonController.class)
@Import(SecurityConfiguration.class)
class LessonControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private LessonService mockLessonService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getProfileAll_ShouldReturnLessonsView_WhenPageIsRequest() throws Exception {
        GroupDTO groupDTO = GroupDTO.builder().name("TR=65").build();
        PersonDTO personDTO = PersonDTO.builder().firstName("Paulo").lastName("Magellan").build();
        ClassroomDTO classroomDTO = ClassroomDTO.builder().name("B404").build();
        CourseDTO courseDTO = CourseDTO.builder().name("Computer Science").build();
        LocalDateTime startTime = LocalDateTime.of(2025, 1, 1, 8, 0, 0);
        LocalDateTime endTime = LocalDateTime.of(2025, 1, 1, 9, 20, 0);

        LessonDTO lessonDTO = LessonDTO.builder().typeLesson("LAB")
                .startTime(startTime)
                .endTime(endTime)
                .personDTO(personDTO)
                .classroomDTO(classroomDTO)
                .groupsDTO(List.of(groupDTO))
                .courseDTO(courseDTO)
                .build();
        Pageable pageable = PageRequest.of(0, 10);

        when(mockLessonService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(lessonDTO)));

        mockMvc.perform(get("/lesson")
                        .param("page", "0")
                        .param("size", "10"))
                        .andExpect(status().isOk())
                        .andExpect(view().name("lesson"))
                        .andExpect(model().attributeExists("lessons", "totalPages", "sizePage", "currentPage"))
                .       andExpect(model().attribute("lessons", hasSize(1)));
    }

    @Test
    void getProfileId_ShouldReturnDetailsView_WhenIdIsGiven() throws Exception {
        int lessonId = 45;
        GroupDTO groupDTO = GroupDTO.builder().name("TR=65").build();
        PersonDTO personDTO = PersonDTO.builder().firstName("Paulo").lastName("Magellan").build();
        ClassroomDTO classroomDTO = ClassroomDTO.builder().name("B404").build();
        CourseDTO courseDTO = CourseDTO.builder().name("Computer Science").build();
        LocalDateTime startTime = LocalDateTime.of(2025, 1, 1, 8, 0, 0);
        LocalDateTime endTime = LocalDateTime.of(2025, 1, 1, 9, 20, 0);

        LessonDTO lessonDTO = LessonDTO.builder()
                .id(45)
                .typeLesson("LAB")
                .startTime(startTime)
                .endTime(endTime)
                .personDTO(personDTO)
                .classroomDTO(classroomDTO)
                .groupsDTO(List.of(groupDTO))
                .courseDTO(courseDTO)
                .build();

        when(mockLessonService.findByIdAsDTO(lessonId)).thenReturn(lessonDTO);

        mockMvc.perform(get("/lesson/get")
                        .param("id", String.valueOf(lessonId)))
                .andExpect(status().isOk())
                .andExpect(view().name("lesson-details"))
                .andExpect(model().attributeExists("lessonDetails"))
                .andExpect(model().attribute("lessonDetails", lessonDTO));

        verify(mockLessonService).findByIdAsDTO(lessonId);
    }

    @Test
    @WithMockUser(authorities = {"STUFF"})
    void getAll_ShouldGetProfileForbidden_WhenUserAuthoritiesAsStuff() throws Exception {
        mockMvc.perform(get("/lesson")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}