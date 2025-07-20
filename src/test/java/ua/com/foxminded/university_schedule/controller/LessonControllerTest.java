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
import ua.com.foxminded.university_schedule.service.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    @MockitoBean
    private TeacherService teacherService;

    @MockitoBean
    private GroupService groupService;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private ClassroomService classroomService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAll_ShouldReturnLessonsView_WhenPageIsRequest() throws Exception {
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
    void getProfile_ShouldReturnDetailsView_WhenIdIsGiven() throws Exception {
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

        mockMvc.perform(get("/lesson/profile")
                        .param("id", String.valueOf(lessonId)))
                .andExpect(status().isOk())
                .andExpect(view().name("lesson-details"))
                .andExpect(model().attributeExists("lessonDetails"))
                .andExpect(model().attribute("lessonDetails", lessonDTO));

        verify(mockLessonService).findByIdAsDTO(lessonId);
    }

    @Test
    void showCreateForm_ShouldGetCreateForm_WhenAllDataCorrect() throws Exception {
        TeacherDTO teacherDTO = TeacherDTO.builder().firstName("John").lastName("Doe").build();
        CourseDTO courseDTO = CourseDTO.builder().name("Mathematics").build();
        ClassroomDTO classroomDTO = ClassroomDTO.builder().name("A101").build();
        GroupDTO groupDTO = GroupDTO.builder().name("CS-21").build();

        Pageable pageable = PageRequest.of(0, 5);

        when(teacherService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(teacherDTO)));
        when(courseService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(courseDTO)));
        when(classroomService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(classroomDTO)));
        when(groupService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(groupDTO)));

        mockMvc.perform(get("/lesson/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("lesson-create"))
                .andExpect(model().attributeExists("lessonDTO", "teachers", "courses", "classrooms", "groups"))
                .andExpect(model().attribute("teachers", hasSize(1)))
                .andExpect(model().attribute("courses", hasSize(1)))
                .andExpect(model().attribute("classrooms", hasSize(1)))
                .andExpect(model().attribute("groups", hasSize(1)));
    }

    @Test
    void deleteById_ShouldRedirectToLessons_WhenIdIsGiven() throws Exception {
        int lessonId = 35;

        mockMvc.perform(post("/lesson/profile/delete")
                        .param("id", String.valueOf(lessonId))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/lesson"))
                .andExpect(flash().attribute("success", "Lesson deleted successful."));

        verify(mockLessonService).deleteById(lessonId);
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void showCreateForm_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(get("/lesson/create"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void createNewLesson_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(post("/lesson/create")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void showUpdateForm_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(get("/lesson/profile/edit")
                        .param("id", "1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void updateLesson_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(post("/lesson/profile/edit")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void deleteById_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(post("/lesson/profile/delete")
                        .param("id", "1")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"TEACHER"})
    void getProfile_ShouldReturnView_WhenUserHasRoleTeacher() throws Exception {
        int lessonId = 10;
        PersonDTO personDTO = PersonDTO.builder().firstName("Alice").lastName("Johnson").build();
        CourseDTO courseDTO = CourseDTO.builder().name("Biology").build();
        ClassroomDTO classroomDTO = ClassroomDTO.builder().name("C303").build();
        GroupDTO groupDTO = GroupDTO.builder().name("BI-22").build();
        LessonDTO lessonDTO = LessonDTO.builder()
                .id(lessonId)
                .typeLesson("LECTURE")
                .courseDTO(courseDTO)
                .groupsDTO(List.of(groupDTO))
                .personDTO(personDTO)
                .classroomDTO(classroomDTO)
                .build();


        when(mockLessonService.findByIdAsDTO(lessonId)).thenReturn(lessonDTO);

        mockMvc.perform(get("/lesson/profile")
                        .param("id", String.valueOf(lessonId)))
                .andExpect(status().isOk())
                .andExpect(view().name("lesson-details"))
                .andExpect(model().attributeExists("lessonDetails"));
    }

    @Test
    void showCreateForm_ShouldHandleCustomPagination_WhenParametersProvided() throws Exception {
        TeacherDTO teacherDTO = TeacherDTO.builder().firstName("Alice").lastName("Johnson").build();
        CourseDTO courseDTO = CourseDTO.builder().name("Biology").build();
        ClassroomDTO classroomDTO = ClassroomDTO.builder().name("C303").build();
        GroupDTO groupDTO = GroupDTO.builder().name("BI-22").build();

        Pageable coursePageable = PageRequest.of(1, 3);
        Pageable teacherPageable = PageRequest.of(0, 2);
        Pageable classroomPageable = PageRequest.of(2, 4);
        Pageable groupPageable = PageRequest.of(1, 6);

        when(teacherService.findAllAsDTO(teacherPageable)).thenReturn(new PageImpl<>(List.of(teacherDTO)));
        when(courseService.findAllAsDTO(coursePageable)).thenReturn(new PageImpl<>(List.of(courseDTO)));
        when(classroomService.findAllAsDTO(classroomPageable)).thenReturn(new PageImpl<>(List.of(classroomDTO)));
        when(groupService.findAllAsDTO(groupPageable)).thenReturn(new PageImpl<>(List.of(groupDTO)));

        mockMvc.perform(get("/lesson/create")
                        .param("coursePage", "1")
                        .param("courseSize", "3")
                        .param("teacherPage", "0")
                        .param("teacherSize", "2")
                        .param("classroomPage", "2")
                        .param("classroomSize", "4")
                        .param("groupPage", "1")
                        .param("groupSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("lesson-create"))
                .andExpect(model().attributeExists("lessonDTO", "teachers", "courses", "classrooms", "groups"));

        verify(teacherService).findAllAsDTO(teacherPageable);
        verify(courseService).findAllAsDTO(coursePageable);
        verify(classroomService).findAllAsDTO(classroomPageable);
        verify(groupService).findAllAsDTO(groupPageable);
    }

    @Test
    void createNewLesson_ShouldGetRedirectToLesson_WhenLessonSaved() throws Exception {
        PersonDTO personDTO = PersonDTO.builder().firstName("Alice").lastName("Johnson").build();
        CourseDTO courseDTO = CourseDTO.builder().name("Biology").build();
        ClassroomDTO classroomDTO = ClassroomDTO.builder().name("C303").build();
        GroupDTO groupDTO = GroupDTO.builder().name("BI-22").build();
        LessonDTO lessonDTO = LessonDTO.builder()
                .typeLesson("LECTURE")
                .startTime(LocalDateTime.of(2025, 8, 1, 14, 0, 0))
                .endTime(LocalDateTime.of(2025, 8, 1, 15, 20, 0))
                .courseDTO(courseDTO)
                .groupsDTO(List.of(groupDTO))
                .personDTO(personDTO)
                .classroomDTO(classroomDTO)
                .build();

        mockMvc.perform(post("/lesson/create")
                .flashAttr("lessonDTO", lessonDTO)
                .with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void updateLesson_ShouldGetRedirectToProfileCurrentUser_WhenUpdatedItsData() throws Exception {
        int lessonId = 10;
        PersonDTO personDTO = PersonDTO.builder().firstName("Alice").lastName("Johnson").build();
        CourseDTO courseDTO = CourseDTO.builder().name("Biology").build();
        ClassroomDTO classroomDTO = ClassroomDTO.builder().name("C303").build();
        GroupDTO groupDTO = GroupDTO.builder().name("BI-22").build();
        LessonDTO lessonDTO = LessonDTO.builder()
                .id(lessonId)
                .typeLesson("LECTURE")
                .startTime(LocalDateTime.of(2025, 8, 1, 14, 0, 0))
                .endTime(LocalDateTime.of(2025, 8, 1, 15, 20, 0))
                .courseDTO(courseDTO)
                .groupsDTO(List.of(groupDTO))
                .personDTO(personDTO)
                .classroomDTO(classroomDTO)
                .build();
        mockMvc.perform(post("/lesson/profile/edit")
                .flashAttr("lessonDTO", lessonDTO)
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/lesson/profile?id=10"));
    }
}