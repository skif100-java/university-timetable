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
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.service.CourseService;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser(authorities = {"ADMIN", "STUFF"})
@WebMvcTest(CourseController.class)
@Import(SecurityConfiguration.class)
class CourseControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private CourseService mockCourseService;

    @MockitoBean
    private TeacherService teacherService;

    @MockitoBean
    private GroupService groupService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAll_ShouldReturnCoursesView_WhenPageIsRequest() throws Exception {

        CourseDTO courseDTO1 = CourseDTO.builder()
                .name("Computer Science")
                .description("The study of algorithms, computing systems, and data processing")
                .build();

        CourseDTO courseDTO2 = CourseDTO.builder()
                .name("Physics")
                .description("Basic principles of mechanics and thermodynamics")
                .build();

        Pageable pageable = PageRequest.of(0, 10);

        when(mockCourseService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(Arrays.asList(courseDTO1, courseDTO2)));

        mockMvc.perform(get("/course")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("course"))
                .andExpect(model().attributeExists("courses", "totalPages", "sizePage", "currentPage"))
                .andExpect(model().attribute("courses", hasSize(2)));

        verify(mockCourseService).findAllAsDTO(pageable);
    }

    @Test
    void getProfile_ShouldReturnDetailsView_WhenWithAllData() throws Exception{
        int courseId = 2;

        CourseDTO courseDTO = CourseDTO.builder()
                .id(2)
                .name("Computer Science")
                .description("The study of algorithms, computing systems, and data processing")
                .build();

        TeacherDTO teacherDTO = TeacherDTO.builder()
                        .id(2)
                                .firstName("John")
                                        .lastName("Doe")
                                                .email("johndoe@mail.com")
                                                        .build();

        GroupDTO groupDTO = GroupDTO.builder()
                        .id(2)
                                .name("QW-23")
                                        .build();

        Pageable teacherPageable = PageRequest.of(0, 5);
        Pageable groupPageable = PageRequest.of(0, 5);

        when(teacherService.findAllAsDTO(teacherPageable)).thenReturn(new PageImpl<>(Collections.singletonList(teacherDTO)));
        when(groupService.findAllAsDTO(groupPageable)).thenReturn(new PageImpl<>(Collections.singletonList(groupDTO)));
        when(mockCourseService.findByIdAsDTO(courseId)).thenReturn(courseDTO);

        mockMvc.perform(get("/course/profile")
                .param("id", String.valueOf(courseId))
                        .param("teacherPage", "0")
                        .param("teacherSize", "5")
                        .param("groupPage", "0")
                        .param("groupSize", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("course-details"))
                .andExpect(model().attributeExists("courseDetails", "teachersDTOPage", "teacherTotalPages",
        "teacherSizePage", "teacherCurrentPage", "groupsDTOPage", "groupTotalPages", "groupSizePage", "groupCurrentPage"))
                .andExpect(model().attribute("courseDetails", courseDTO))
                .andExpect(model().attribute("teachersDTOPage", hasSize(1)))
                .andExpect(model().attribute("groupsDTOPage", hasSize(1)));

        verify(mockCourseService).findByIdAsDTO(courseId);
        verify(teacherService).findAllAsDTO(teacherPageable);
        verify(groupService).findAllAsDTO(groupPageable);
    }

    @Test
    void getProfile_ShouldReturn400_WhenIpParameterIsMissing() throws Exception {
         mockMvc.perform(get("/course/profile"))
                 .andExpect(status().isBadRequest());
    }
    @Test
    void editProfileForm_ShouldReturnEditView_WhenCorrectCourseData() throws Exception {
        int courseId = 3;
        CourseDTO courseDTO = CourseDTO.builder()
                .id(courseId)
                .name("Java Programming")
                .description("Learn Java programming")
                .build();

        when(mockCourseService.findByIdAsDTO(courseId)).thenReturn(courseDTO);

        mockMvc.perform(get("/course/profile/edit")
                .param("id", String.valueOf(courseId)))
                .andExpect(status().isOk())
                .andExpect(view().name("course-edit-profile"))
                .andExpect(model().attributeExists("courseDTO"))
                .andExpect(model().attribute("courseDTO", courseDTO));

        verify(mockCourseService).findByIdAsDTO(courseId);
    }

    @Test
    void editProfileForm_ShouldReturn400_WhenIdParameterIsMissing() throws Exception {
        mockMvc.perform(get("/course/profile/edit"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void editProfileForm_ShouldReturn400_WhenIdParameterIsInvalid() throws Exception {
        mockMvc.perform(get("/course/profile/edit")
                .param("id", "not-a-number"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProfile_ShouldRedirectToProfile_WhenValidData() throws Exception {
        CourseDTO courseDTO = CourseDTO.builder()
                .id(2)
                .name("Java Programming")
                .description("Learn Java programming")
                .build();

        mockMvc.perform(post("/course/profile/edit")
                        .with(csrf())
                .flashAttr("courseDTO", courseDTO))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/course/profile?id=2"))
                .andExpect(flash().attribute("success", "Profile updated successfully!"));

        verify(mockCourseService).update(courseDTO);
    }

    @Test
    void deleteById_ShouldRedirectToCourse_WhenValidId() throws Exception {
        int courseId = 1;
        mockMvc.perform(post("/course/profile/delete")
                .with(csrf())
                .param("id", String.valueOf(courseId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/course"))
                .andExpect(flash().attribute("success", "Course deleted successfully!"));

        verify(mockCourseService).deleteById(courseId);
    }

    @Test
    void showCreateForm_ShouldReturnCreateForm_WhenUserHasAccess() throws Exception {
        mockMvc.perform(get("/course/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("course-create"))
                .andExpect(model().attributeExists("courseDTO"));
    }

    @Test
    void addNewCourse_ShouldRedirectToCourses_WhenAllValuesCorrect() throws Exception {
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setName("Java Programming");
        courseDTO.setDescription("Learn Java programming");

        mockMvc.perform(post("/course/create")
                .flashAttr("courseDTO", courseDTO)
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/course"))
                .andExpect(flash().attributeExists("success"));
        verify(mockCourseService).saveNewCourse(courseDTO);
    }

    @Test
    @WithMockUser(authorities = {"STUFF"})
    void addNewCourse_ShouldRedirectToCourses_WhenUserAuthoritiesAsStaff() throws Exception {
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setName("Java Programming");
        courseDTO.setDescription("Learn Java programming");

        mockMvc.perform(post("/course/create")
                        .flashAttr("courseDTO", courseDTO)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/course"))
                .andExpect(flash().attributeExists("success"));
        verify(mockCourseService).saveNewCourse(courseDTO);
    }

    @Test
    @WithMockUser(authorities = {"TEACHER"})
    void addNewCourse_ShouldGetForbidden_WhenUserAuthoritiesAsTeacher() throws Exception {
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setName("Java Programming");
        courseDTO.setDescription("Learn Java programming");

        mockMvc.perform(post("/course/create")
                        .with(csrf()))
                .andExpect(status().isForbidden());
        verify(mockCourseService, never()).saveNewCourse(courseDTO);
    }

    @Test
    void removeTeacher_ShouldRedirectToCourseProfile_WhenRemovedTeacher() throws Exception {
        int courseId = 3;
        int teacherId = 2;

        mockMvc.perform(post("/course/profile/remove-teacher")
                .with(csrf())
                .param("courseId", String.valueOf(courseId))
                .param("teacherId", String.valueOf(teacherId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/course/profile?id=3"))
                .andExpect(flash().attribute("success", "Teacher removed successfully!"));
        verify(mockCourseService).removeTeacher(courseId, teacherId);
    }

    @Test
    @WithMockUser(authorities = {"STUFF"})
    void removeTeacher_ShouldReturnRedirectToCourse_WhenUserAuthoritiesAsStuff() throws Exception {
        int courseId = 3;
        int teacherId = 4;

        mockMvc.perform(post("/course/profile/remove-teacher")
                .with(csrf())
                .param("courseId", String.valueOf(courseId))
                .param("teacherId", String.valueOf(teacherId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/course/profile?id=3"))
                .andExpect(flash().attribute("success", "Teacher removed successfully!"));
        verify(mockCourseService).removeTeacher(courseId, teacherId);
    }

    @Test
    void removeTeacher_ShouldRedirectToProfile_WhenCourseTeacherFormIsEmpty() throws Exception {

        mockMvc.perform(post("/course/profile/remove-teacher")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/course/profile**"));
    }

    @Test
    void addTeacher_ShouldRedirectToCourseProfile_WhenAddedTeacher() throws Exception {
        int courseId = 3;
        int teacherId = 2;

        mockMvc.perform(post("/course/profile/add-teacher")
                        .with(csrf())
                        .param("courseId", String.valueOf(courseId))
                        .param("teacherId", String.valueOf(teacherId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/course/profile?id=3"))
                .andExpect(flash().attribute("success", "Teacher added successfully!"));
        verify(mockCourseService).addTeacher(courseId, teacherId);
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void addTeacher_ShouldGetForbidden_WhenUserAuthoritiesAsStudent() throws Exception {
        int courseId = 3;
        int teacherId = 5;

        mockMvc.perform(post("/course/profile/add-teacher")
                .with(csrf())
                        .param("courseId", String.valueOf(courseId))
                        .param("teacherId", String.valueOf(teacherId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void removeGroup_ShouldRedirectToCourseProfile_WhenRemovedGroup() throws Exception {
        int courseId = 3;
        int groupId = 2;

        mockMvc.perform(post("/course/profile/remove-group")
                        .with(csrf())
                        .param("courseId", String.valueOf(courseId))
                        .param("groupId", String.valueOf(groupId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/course/profile?id=3"))
                .andExpect(flash().attribute("success", "Group removed successfully!"));
        verify(mockCourseService).removeGroup(courseId, groupId);
    }

    @Test
    void removeGroup_ShouldRedirectToProfile_WhenGroupCourseFormIsEmpty() throws Exception {

        mockMvc.perform(post("/course/profile/remove-group")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/course/profile**"));
    }

    @Test
    void addGroup_ShouldRedirectToCourseProfile_WhenAddedGroup() throws Exception {
        int courseId = 3;
        int groupId = 2;

        mockMvc.perform(post("/course/profile/add-group")
                        .with(csrf())
                        .param("courseId", String.valueOf(courseId))
                        .param("groupId", String.valueOf(groupId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/course/profile?id=3"))
                .andExpect(flash().attribute("success", "Group added successfully!"));
        verify(mockCourseService).addGroup(courseId, groupId);
    }

    @Test
    @WithMockUser(username = "alijohn@example.com", authorities = {"STUDENT"})
    void deleteById_ShouldForbidden_WhenUserAuthoritiesAsStudent() throws Exception {
        int courseId = 1;
        mockMvc.perform(post("/course/profile/delete")
                        .with(csrf())
                        .param("id", String.valueOf(courseId)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAnonymousUser
    void getAll_ShouldViewListCourse_WhenUserNotAuthorized() throws Exception {
        CourseDTO courseDTO1 = CourseDTO.builder()
                .name("Computer Science")
                .description("The study of algorithms, computing systems, and data processing")
                .build();

        Pageable pageable = PageRequest.of(0, 10);

        when(mockCourseService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(Collections.singletonList(courseDTO1)));

        mockMvc.perform(get("/course")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    @WithAnonymousUser
    void getAll_ShouldGetRedirectToLogin_WhenAnonymousUserTriesToGoToProfile() throws Exception {
        mockMvc.perform(get("/course/profile?id=1")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }
}