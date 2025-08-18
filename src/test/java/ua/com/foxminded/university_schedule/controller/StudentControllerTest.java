package ua.com.foxminded.university_schedule.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ua.com.foxminded.university_schedule.config.SecurityConfiguration;
import ua.com.foxminded.university_schedule.dto.*;
import ua.com.foxminded.university_schedule.model.enums.LessonType;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.LessonService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.StudentService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@WithMockUser(authorities = {"ADMIN"})
@WebMvcTest(StudentController.class)
@Import(SecurityConfiguration.class)
class StudentControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private LessonService lessonService;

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
    @WithMockUser(authorities = {"TEACHER", "STUFF", "STUDENT"})
    void showCreateForm_ShouldGetForbidden_WhenUserHasNotRoleAdmin() throws Exception {
        mockMvc.perform(get("/student/create")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void showCreateForm_ShouldReturnCreateView_WhenCalled() throws Exception {
        GroupDTO groupDTO = GroupDTO.builder()
                        .id(3)
                                .name("SW-12")
                                        .build();

        Pageable pageable = PageRequest.of(0, 2);
        List<GroupDTO> listGroup = Arrays.asList(groupDTO);
        Page<GroupDTO> groupsDTOPage = new PageImpl<>(listGroup, PageRequest.of(0, 2), 1);
        when(groupService.findAllAsDTO(pageable)).thenReturn(groupsDTOPage);

        mockMvc.perform(get("/student/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("student-create"))
                .andExpect(model().attributeExists("groupsDTOPage"))
                .andExpect(model().attribute("groupTotalPages", 1))
                .andExpect(model().attribute("groupSizePage", 2))
                .andExpect(model().attribute("groupCurrentPage", 0));

        verify(groupService).findAllAsDTO(pageable);
    }

    @Test
    void createStudent_ShouldRedirectToCurrentPage_WhenValidData() throws Exception {
        StudentRegisterDTO studentRegisterDTO = new StudentRegisterDTO();
        studentRegisterDTO.setFirstName("Julio");
        studentRegisterDTO.setLastName("McMael");
        studentRegisterDTO.setEmail("juliomcmail@mail.com");
        studentRegisterDTO.setRole("STUDENT");
        studentRegisterDTO.setPassword("1234");
        studentRegisterDTO.setConfirmPassword("1234");

        mockMvc.perform(post("/student/create")
                        .flashAttr("studentRegisterDTO", studentRegisterDTO)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student"))
                .andExpect(flash().attribute("success", "Student created successfully!"));


        verify(mockStudentService).saveNewStudent(studentRegisterDTO);
    }

    @Test
    @WithMockUser(authorities = {"TEACHER", "STUDENT"})
    void createStudent_ShouldRedirectForbidden_WhenUserAuthorizedAsTeacherOrStudent() throws Exception {
        StudentRegisterDTO studentRegisterDTO = new StudentRegisterDTO();
        studentRegisterDTO.setFirstName("Julio");
        studentRegisterDTO.setLastName("McMael");
        studentRegisterDTO.setEmail("juliomcmail@mail.com");
        studentRegisterDTO.setRole("STUDENT");
        studentRegisterDTO.setPassword("1234");
        studentRegisterDTO.setConfirmPassword("1234");

        mockMvc.perform(post("/student/create")
                        .flashAttr("studentRegisterDTO", studentRegisterDTO)
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(mockStudentService, never()).saveNewStudent(studentRegisterDTO);
    }

    @Test
    @WithAnonymousUser
    void createStudent_ShouldRedirectToLogin_WhenNoUserAuthenticated() throws Exception {
        mockMvc.perform(get("/student/create")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void showGroupChangeForm_ShouldGetViewForm_WhenCalled() throws Exception {
        int studentId = 1;
        GroupDTO groupDTO = GroupDTO.builder()
                .id(3)
                .name("SW-12")
                .build();

        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setId(1);
        studentDTO.setFirstName("John");
        studentDTO.setLastName("Doe");
        studentDTO.setEmail("john.doe@example.com");


        Pageable pageable = PageRequest.of(0, 2);
        List<GroupDTO> listGroup = Arrays.asList(groupDTO);
        Page<GroupDTO> groupsDTOPage = new PageImpl<>(listGroup, PageRequest.of(0, 2), 1);

        when(mockStudentService.findByIdAsDTO(studentId)).thenReturn(studentDTO);
        when(groupService.findAllAsDTO(pageable)).thenReturn(groupsDTOPage);

        mockMvc.perform(get("/student/profile/change-group")
                .with(csrf())
                .param("id", String.valueOf(studentId)))
                .andExpect(status().isOk())
                .andExpect(view().name("change-student-group"))
                .andExpect(model().attributeExists("studentDTO"))
                .andExpect(model().attributeExists("groupsDTOPage"))
                .andExpect(model().attribute("groupTotalPages", 1))
                .andExpect(model().attribute("groupSizePage", 2))
                .andExpect(model().attribute("groupCurrentPage", 0));

        verify(mockStudentService).findByIdAsDTO(studentId);
        verify(groupService).findAllAsDTO(pageable);
    }

    @Test
    @WithMockUser(authorities = {"TEACHER", "STUDENT"})
    void showGroupChangeForm_ShouldGetForbidden_WhenUserAuthorizedAsTeacherOrStudent() throws Exception {
        int studentId = 1;
        GroupDTO groupDTO = GroupDTO.builder()
                .id(3)
                .name("SW-12")
                .build();

        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setId(1);
        studentDTO.setFirstName("John");
        studentDTO.setLastName("Doe");
        studentDTO.setEmail("john.doe@example.com");


        Pageable pageable = PageRequest.of(0, 2);
        List<GroupDTO> listGroup = Arrays.asList(groupDTO);
        Page<GroupDTO> groupsDTOPage = new PageImpl<>(listGroup, PageRequest.of(0, 2), 1);

        when(mockStudentService.findByIdAsDTO(studentId)).thenReturn(studentDTO);
        when(groupService.findAllAsDTO(pageable)).thenReturn(groupsDTOPage);

        mockMvc.perform(get("/student/profile/change-group")
                        .with(csrf())
                        .param("id", String.valueOf(studentId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void changeGroupStudent_ShouldGetBadRequest_WhenInvalidData() throws Exception {

        mockMvc.perform(get("/student/profile/change-group")
                        .param("text", "text")
                        .param("test", "test"))
                .andExpect(status().isBadRequest());

        verify(mockStudentService, never()).changeGroupStudent(1, 2);
    }

    @Test
    void changeGroupStudent_ShouldRedirectToProfile_WhenValidData() throws Exception {
      int studentId = 3;
      int groupId = 1;
        doNothing().when(mockStudentService).changeGroupStudent(studentId, groupId);

        mockMvc.perform(post("/student/profile/change-group")
                        .with(csrf())
                        .param("studentId", String.valueOf(studentId))
                        .param("groupId", String.valueOf(groupId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/profile?id=3"));

        verify(mockStudentService).changeGroupStudent(studentId, groupId);
    }

    @Test
    void showStudentsInGroup_ShouldReturnStudentView_WhenValidStudentId() throws Exception {
        int studentId = 1;

        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setId(1);
        studentDTO.setFirstName("John");
        studentDTO.setLastName("Doe");
        studentDTO.setEmail("john.doe@example.com");
        when(mockStudentService.findByIdAsDTO(studentId)).thenReturn(studentDTO);

        mockMvc.perform(get("/student/profile/view-students")
                .with(csrf())
                .param("id", String.valueOf(studentId)))
                .andExpect(status().isOk())
                .andExpect(view().name("view-students"))
                .andExpect(model().attributeExists("studentDTO"))
                .andExpect(model().attribute("studentDTO", studentDTO));

        verify(mockStudentService).findByIdAsDTO(studentId);
    }

    @Test
    @WithMockUser(authorities = {"ADMIN", "STUFF", "TEACHER", "STUDENT"})
    void showStudentsInGroup_ShouldGetAccessToStudentView_WhenAutorizedAnyRole() throws Exception {
        int studentId = 1;

        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setId(1);
        studentDTO.setFirstName("John");
        studentDTO.setLastName("Doe");
        studentDTO.setEmail("john.doe@example.com");
        when(mockStudentService.findByIdAsDTO(studentId)).thenReturn(studentDTO);

        mockMvc.perform(get("/student/profile/view-students")
                        .with(csrf())
                        .param("id", String.valueOf(studentId)))
                .andExpect(status().isOk())
                .andExpect(view().name("view-students"))
                .andExpect(model().attributeExists("studentDTO"))
                .andExpect(model().attribute("studentDTO", studentDTO));

        verify(mockStudentService).findByIdAsDTO(studentId);
    }

    @Test
    void deleteById_ShouldRedirectToStudentPage_WhenIdCorrect() throws Exception {
        int studentId = 3;

        mockMvc.perform(post("/student/profile/delete")
                        .param("id", String.valueOf(studentId))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student"))
                .andExpect(flash().attribute("success", "Student deleted successfully!"));
    }

    @Test
    void deleteById_ShouldBadRequest_WhenInvalidId() throws Exception {

        mockMvc.perform(post("/student/profile/delete")
                        .param("idInvalid", "idInvalid")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT", "TEACHER", "STUFF"})
    void deleteById_ShouldGetForbidden_WhenUserAuthorizedNotAdmin() throws Exception {
        int studentId = 8;

        mockMvc.perform(post("/student/profile/delete")
                        .param("id", String.valueOf(studentId))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void viewLessonsStudent_ShouldReturnStudentScheduleView_WhenValidStudentId() throws Exception {
        int studentId = 1;
        GroupDTO groupDTO = GroupDTO.builder().name("TR=65").build();

        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setId(1);
        studentDTO.setFirstName("John");
        studentDTO.setLastName("Doe");
        studentDTO.setEmail("john.doe@example.com");
        studentDTO.setGroupDTO(groupDTO);

        when(mockStudentService.findByIdAsDTO(studentId)).thenReturn(studentDTO);

        mockMvc.perform(get("/student/schedule")
                        .param("id", String.valueOf(studentId)))
                .andExpect(status().isOk())
                .andExpect(view().name("student-schedule"))
                .andExpect(model().attributeExists("studentDTO"))
                .andExpect(model().attribute("studentDTO", studentDTO));

        verify(mockStudentService).findByIdAsDTO(studentId);
    }

    @Test
    @WithMockUser(authorities = {"ADMIN", "STUFF", "TEACHER"})
    void viewLessonsStudent_ShouldForbidden_WhenAuthorizedNotAsStudent() throws Exception {
        int studentId = 2;

        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setId(2);
        studentDTO.setFirstName("Jane");
        studentDTO.setLastName("Smith");
        studentDTO.setEmail("jane.smith@example.com");
        studentDTO.setGroupDTO(null);

        when(mockStudentService.findByIdAsDTO(studentId)).thenReturn(studentDTO);

        mockMvc.perform(get("/student/schedule")
                        .param("id", String.valueOf(studentId)))
                .andExpect(status().isForbidden());

    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void viewWeekSchedule_ShouldReturnWeekScheduleView_WhenValidStudentIdAndDefaultWeekOffset() throws Exception {
        int studentId = 1;
        int weekOffset = 0;

        CourseDTO courseDTO = CourseDTO.builder()
                .name("Computer Science")
                .description("The study of algorithms, computing systems, and data processing")
                .build();

        ClassroomDTO classroomDTO = ClassroomDTO.builder().name("B404").floor(4).build();

        PersonDTO personDTO = PersonDTO.builder()
                .firstName("Josh")
                .lastName("Smith")
                .email("joshsmith@mail.com")
                .build();

        GroupDTO groupDTO = GroupDTO.builder()
                .id(3)
                .name("WQ-23")
                .build();

        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setId(1);
        studentDTO.setFirstName("John");
        studentDTO.setLastName("Doe");
        studentDTO.setEmail("john.doe@example.com");
        studentDTO.setGroupDTO(groupDTO);

        LessonDTO lessonDTO1 = new LessonDTO();
        lessonDTO1.setId(1);
        lessonDTO1.setCourseDTO(courseDTO);
        lessonDTO1.setClassroomDTO(classroomDTO);
        lessonDTO1.setPersonDTO(personDTO);

        LessonDTO lessonDTO2 = new LessonDTO();
        lessonDTO2.setId(2);
        lessonDTO2.setCourseDTO(courseDTO);
        lessonDTO2.setClassroomDTO(classroomDTO);
        lessonDTO2.setPersonDTO(personDTO);

        List<LessonDTO> lessonsDTO = Arrays.asList(lessonDTO1, lessonDTO2);

        when(mockStudentService.findByIdAsDTO(studentId)).thenReturn(studentDTO);
        when(lessonService.getScheduleBetween(any(), any())).thenReturn(lessonsDTO);

        mockMvc.perform(get("/student/week-schedule")
                        .param("id", String.valueOf(studentId))
                        .param("weekOffset", String.valueOf(weekOffset)))
                .andExpect(status().isOk())
                .andExpect(view().name("week-schedule-student"))
                .andExpect(model().attributeExists("studentDTO", "lessonsDTO", "weekOffset"))
                .andExpect(model().attribute("studentDTO", studentDTO))
                .andExpect(model().attribute("lessonsDTO", lessonsDTO))
                .andExpect(model().attribute("weekOffset", weekOffset));

        verify(mockStudentService).findByIdAsDTO(studentId);
        verify(lessonService).getScheduleBetween(any(), any());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void viewDaySchedule_ShouldReturnDayScheduleView_WhenValidStudentIdAndSpecificDate() throws Exception {
        int studentId = 2;
        LocalDate dateParam = LocalDate.of(2025, 1, 10);

        LocalDateTime startOfDay = dateParam.atStartOfDay();
        LocalDateTime endOfDay = dateParam.atTime(LocalTime.MAX);

        PersonDTO personDTO = PersonDTO.builder()
                .firstName("Josh")
                .lastName("Smith")
                .email("joshsmith@mail.com")
                .build();

        CourseDTO courseDTO = CourseDTO.builder()
                .name("Computer Science")
                .description("The study of algorithms, computing systems, and data processing")
                .build();

        ClassroomDTO classroomDTO = ClassroomDTO.builder().name("B404").floor(4).build();

        LessonDTO lessonDTO1 = new LessonDTO();
        lessonDTO1.setPersonDTO(personDTO);
        lessonDTO1.setTypeLesson(String.valueOf(LessonType.LECTURE));
        lessonDTO1.setStartTime(LocalDateTime.of(2025, 1, 10, 8, 0));
        lessonDTO1.setEndTime(LocalDateTime.of(2025, 1, 10, 8, 45));
        lessonDTO1.setCourseDTO(courseDTO);
        lessonDTO1.setClassroomDTO(classroomDTO);

        LessonDTO lessonDTO2 = new LessonDTO();
        lessonDTO2.setPersonDTO(personDTO);
        lessonDTO2.setTypeLesson(String.valueOf(LessonType.PRACTICE));
        lessonDTO2.setStartTime(LocalDateTime.of(2025, 1, 10, 9, 0));
        lessonDTO2.setEndTime(LocalDateTime.of(2025, 1, 10, 9, 45));
        lessonDTO2.setCourseDTO(courseDTO);
        lessonDTO2.setClassroomDTO(classroomDTO);


        List<LessonDTO> lessonsDTO = Arrays.asList(lessonDTO1, lessonDTO2);

        GroupDTO groupDTO = GroupDTO.builder()
                .name("TR=65")
                .lessonsDTO(lessonsDTO)
                .build();

        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setId(studentId);
        studentDTO.setFirstName("Jane");
        studentDTO.setLastName("Smith");
        studentDTO.setEmail("jane.smith@example.com");
        studentDTO.setGroupDTO(groupDTO);

        Map<String, Object> dailySchedule = new LinkedHashMap<>();
        for (int i = 1; i <= 6; i++) {
            Map<String, Object> period = new HashMap<>();
            period.put("number", i);
            period.put("time", i == 1 ? "08:00-08:45" : "09:00-09:45");
            period.put("hasLesson", i == 1);
            period.put("lesson", i == 1 ? lessonDTO1 : null);
            period.put("breakDuration", i < 6 ? "15 minutes" : null);

            dailySchedule.put("lesson" + i, period);
        }

        when(mockStudentService.findByIdAsDTO(studentId)).thenReturn(studentDTO);
        when(lessonService.getScheduleBetween(startOfDay, endOfDay)).thenReturn(lessonsDTO);
        when(lessonService.getDailySchedule(lessonsDTO)).thenReturn(dailySchedule);

        mockMvc.perform(get("/student/day-schedule")
                        .param("id", String.valueOf(studentId))
                        .param("date", String.valueOf(dateParam)))
                .andExpect(status().isOk())
                .andExpect(view().name("day-schedule-student"))
                .andExpect(model().attributeExists("studentDTO", "dailySchedule", "currentDate", "formattedDate", "dayOfWeek"))
                .andExpect(model().attribute("studentDTO", studentDTO))
                .andExpect(model().attribute("dailySchedule", dailySchedule))
                .andExpect(model().attribute("formattedDate", "10.01.2025"))
                .andExpect(model().attribute("dayOfWeek", "Friday"));

        verify(mockStudentService).findByIdAsDTO(studentId);
        verify(lessonService).getScheduleBetween(startOfDay, endOfDay);
        verify(lessonService).getDailySchedule(lessonsDTO);
    }

    @Test
    @WithMockUser(authorities = {"ADMIN", "STUFF", "TEACHER"})
    void viewLessonsStudent_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(get("/student/schedule")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN", "STUFF", "TEACHER"})
    void viewDaySchedule_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(get("/student/day-schedule")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN", "STUFF", "TEACHER"})
    void viewWeekSchedule_ShouldGetForbidden_WhenUserHasRoleStudent() throws Exception {
        mockMvc.perform(get("/student/week-schedule")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}