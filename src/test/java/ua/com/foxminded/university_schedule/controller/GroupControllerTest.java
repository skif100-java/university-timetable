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
import ua.com.foxminded.university_schedule.dto.form.GroupStudentForm;
import ua.com.foxminded.university_schedule.service.CourseService;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.StudentService;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser(authorities = {"ADMIN", "STUFF"})
@WebMvcTest(GroupController.class)
@Import(SecurityConfiguration.class)
class GroupControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private GroupService mockGroupService;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private GroupStudentForm groupStudentForm;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAll_ShouldReturnGroupsView_WhenPageIsRequest() throws  Exception {
        CourseDTO courseDTO = CourseDTO.builder()
                .name("Computer Science")
                .build();
        PersonDTO personDTO1 = PersonDTO.builder()
                .firstName("Paulo")
                .lastName("Magellan")
                .email("paulomagellan@email.com")
                .build();
        PersonDTO personDTO2 = PersonDTO.builder().firstName("Paulo").lastName("Machiavelli").email("paulomachiavelli@email.com").build();

        GroupDTO groupDTO = GroupDTO.builder()
                .name("TR=65")
                .coursesDTO(List.of(courseDTO))
                .personsDTO(List.of(personDTO1, personDTO2))
                .build();

        Pageable pageable = PageRequest.of(0, 10);

        when(mockGroupService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(groupDTO)));

        mockMvc.perform(get("/group")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("group"))
                .andExpect(model().attributeExists("groups", "totalPages", "sizePage", "currentPage"))
                .andExpect(model().attribute("groups", hasSize(1)));
    }

    @Test
    void getProfile_ShouldReturnDetailsView_WhenIdIsGiven() throws Exception {
        int groupId = 3;

        FacultyDTO facultyDTO = FacultyDTO.builder()
                .name("Mathematics")
                .build();

        CourseDTO courseDTO = CourseDTO.builder()
                .name("Computer Science")
                .build();

        PersonDTO personDTO1 = PersonDTO.builder()
                .firstName("Paulo")
                .lastName("Magellan")
                .build();

        GroupDTO groupDTO = GroupDTO.builder()
                .id(3)
                .name("TR=65")
                .coursesDTO(List.of(courseDTO))
                .personsDTO(List.of(personDTO1))
                .facultyDTO(facultyDTO)
                .build();

        StudentDTO studentDTO = StudentDTO.builder()
                .firstName("Charly")
                .lastName("Chaplin")
                .email("charlychaplin@example.com")
                .build();

        Pageable pageable = PageRequest.of(0, 10);

        when(courseService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(Collections.singletonList(courseDTO)));
        when(studentService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(Collections.singletonList(studentDTO)));
        when(mockGroupService.findByIdAsDTO(groupId)).thenReturn(groupDTO);

        mockMvc.perform(get("/group/profile")
                .param("id", String.valueOf(groupId)))
                .andExpect(status().isOk())
                .andExpect(view().name("group-details"))
                .andExpect(model().attributeExists("groupDetails", "coursesDTOPage", "studentsDTOPage"))
                .andExpect(model().attribute("groupDetails", groupDTO))
                .andExpect(model().attribute("coursesDTOPage", hasSize(1)))
                .andExpect(model().attribute("studentsDTOPage", hasSize(1)));

        verify(courseService).findAllAsDTO(pageable);
        verify(studentService).findAllAsDTO(pageable);
        verify(mockGroupService).findByIdAsDTO(groupId);
    }

    @Test
    void getProfile_ShouldGetBadRequest_WhenIpParameterIsMissing() throws Exception {
        mockMvc.perform(get("/group/profile"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = {"TEACHER"})
    void getAll_ShouldGetProfileForbidden_WhenUserAuthorizedAsTeacher() throws Exception {
        mockMvc.perform(get("/group/profile/edit")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void editProfileForm_ShouldReturnEditForm_WhenCorrectData() throws Exception {
        int groupId = 5;
        GroupDTO groupDTO = GroupDTO.builder()
                .id(groupId)
                .name("WQ-23")
                .build();
        when(mockGroupService.findByIdAsDTO(groupId)).thenReturn(groupDTO);

        mockMvc.perform(get("/group/profile/edit")
                .param("id", String.valueOf(groupId)))
                .andExpect(status().isOk())
                .andExpect(view().name("group-edit-profile"))
                .andExpect(model().attributeExists("groupDTO"))
                .andExpect(model().attribute("groupDTO", groupDTO));

        verify(mockGroupService).findByIdAsDTO(groupId);
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void editProfileForm_ShouldGetProfileForbidden_WhenUserAuthorizedAsStudent() throws Exception {
        mockMvc.perform(get("/group/profile/edit"))
                .andExpect(status().isForbidden());
    }

    @Test
    void editProfileForm_ShouldReturn400_WhenIdParameterIsInvalid() throws Exception {
        mockMvc.perform(get("/group/profile/edit")
                        .param("id", "not-a-number"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProfile_ShouldRedirectToProfile_WhenValidData() throws Exception {
        GroupDTO groupDTO = GroupDTO.builder()
                .id(9)
                .name("WQ-23")
                .build();
        mockMvc.perform(post("/group/profile/edit")
                .with(csrf())
                .flashAttr("groupDTO", groupDTO))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/group/profile?id=9"))
                .andExpect(flash().attribute("success", "Profile updated successfully!"));

        verify(mockGroupService).update(groupDTO);
    }

    @Test
    void deleteById_ShouldRedirectToGroup_WhenValidId() throws Exception {
        int groupId = 4;
        mockMvc.perform(post("/group/profile/delete")
                .with(csrf())
                .param("id", String.valueOf(groupId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/group?id=4"))
                .andExpect(flash().attribute("success", "Group deleted successfully!"));
        verify(mockGroupService).deleteById(groupId);
    }

    @Test
    @WithMockUser(authorities = {"STUFF"})
    void deleteById_ShouldGetForbidden_WhenUserAuthorizedAsStuff() throws Exception {
        mockMvc.perform(post("/group/profile/delete")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void showCreateForm_ShouldGetCreateForm_WhenAllDataCorrect() throws Exception {
        mockMvc.perform(get("/group/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("group-create"))
                .andExpect(model().attributeExists("groupDTO"));
    }

    @Test
    void addNewGroup_ShouldRedirectToGroup_WhenAllParametersCorrect() throws Exception {
        GroupDTO groupDTO = new GroupDTO();
        groupDTO.setName("RT-98");

        mockMvc.perform(post("/group/create")
                .flashAttr("groupDTO", groupDTO)
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/group"))
                .andExpect(flash().attribute("success", "Group added successfully!"));

        verify(mockGroupService).saveNewGroup(groupDTO);
    }

    @Test
    @WithMockUser(authorities = {"TEACHER"})
    void addNewGroup_ShouldGetForbidden_WhenUserAuthorizedAsTeacher() throws Exception {
        GroupDTO groupDTO = new GroupDTO();
        groupDTO.setName("RT-98");

        mockMvc.perform(post("/group/create")
                        .flashAttr("groupDTO", groupDTO)
                        .with(csrf()))
                .andExpect(status().isForbidden());
        verify(mockGroupService, never()).saveNewGroup(groupDTO);
    }

    @Test
    void addCourseToGroup_ShouldRedirectToGroupProfile_WhenAddedCourseToGroup() throws Exception {
        int groupId = 4;
        int courseId = 6;

        mockMvc.perform(post("/group/profile/add-course")
                .with(csrf())
                .param("groupId", String.valueOf(groupId))
                .param("courseId", String.valueOf(courseId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/group/profile?id=4"))
                .andExpect(flash().attribute("success", "Course added successfully!"));

        verify(mockGroupService).aadCourseToGroup(groupId, courseId);
    }

    @Test
    @WithMockUser(authorities = {"STUFF"})
    void addCourseToGroup_ShouldRedirectToGroupProfile_WhenUserAuthorizedAsStuff() throws Exception {
        int groupId = 3;
        int courseId = 7;

        mockMvc.perform(post("/group/profile/add-course")
                        .with(csrf())
                        .param("groupId", String.valueOf(groupId))
                        .param("courseId", String.valueOf(courseId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/group/profile?id=3"))
                .andExpect(flash().attribute("success", "Course added successfully!"));

        verify(mockGroupService).aadCourseToGroup(groupId, courseId);
    }

    @Test
    @WithMockUser(authorities = {"TEACHER", "STUDENT"})
    void addCourseToGroup_ShouldGetForbidden_WhenUserAuthorityAsTeacherOrStudent() throws Exception {
        int groupId = 2;
        int courseId = 1;

        mockMvc.perform(post("/group/profile/add-course")
                .with(csrf())
                .param("groupId", String.valueOf(groupId))
                .param("courseId", String.valueOf(courseId)))
                .andExpect(status().isForbidden());

        verify(mockGroupService, never()).aadCourseToGroup(groupId, courseId);
    }

    @Test
    void addCourseToGroup_ShouldRedirect_WhenValidationFails() throws Exception {
        mockMvc.perform(post("/group/profile/add-course")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/group/profile**"));
    }

    @Test
    void removeCourseFromGroup_ShouldRedirectToGroupProfile_WhenRemovedCourseFromGroup() throws Exception {
        int groupId = 2;
        int courseId = 34;

        mockMvc.perform(post("/group/profile/remove-course")
                        .with(csrf())
                        .param("groupId", String.valueOf(groupId))
                        .param("courseId", String.valueOf(courseId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/group/profile?id=2"))
                .andExpect(flash().attribute("success", "Course removed successfully!"));

        verify(mockGroupService).removeCourseFromGroup(groupId, courseId);
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void removeCourseFromGroup_ShouldGetForbidden_WhenUserAuthorizedAsStudent() throws Exception {
        int groupId = 7;
        int courseId = 1;

        mockMvc.perform(post("/group/profile/remove-course")
                        .with(csrf())
                        .param("groupId", String.valueOf(groupId))
                        .param("courseId", String.valueOf(courseId)))
                .andExpect(status().isForbidden());

        verify(mockGroupService, never()).removeCourseFromGroup(groupId, courseId);
    }

    @Test
    void removeCourseFromGroup_ShouldRedirect_WhenValidationFails() throws Exception {
        mockMvc.perform(post("/group/profile/remove-course")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/group/profile**"));
    }

    @Test
    void addStudentToGroup_ShouldRedirectToGroupProfile_whenAddedStudentToGroup() throws Exception {
        int groupId = 1;
        int studentId = 29;

        mockMvc.perform(post("/group/profile/add-student")
                        .with(csrf())
                        .param("groupId", String.valueOf(groupId))
                        .param("studentId", String.valueOf(studentId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/group/profile?id=1"))
                .andExpect(flash().attribute("success", "Student added successfully!"));
    }

    @Test
    @WithMockUser(authorities = {"TEACHER", "STUDENT"})
    void addStudentToGroup_ShouldGetForbidden_WhenUserAuthorityAsTeacherOrStudent() throws Exception {
        int groupId = 6;
        int studentId = 14;

        mockMvc.perform(post("/group/profile/add-student")
                        .with(csrf())
                        .param("groupId", String.valueOf(groupId))
                        .param("studentId", String.valueOf(studentId)))
                .andExpect(status().isForbidden());

        verify(mockGroupService, never()).addStudentByIdOrEmail(groupStudentForm);
    }

    @Test
    void removeStudentFromGroup_ShouldRedirectToGroupProfile_whenRemovedStudentFromGroup() throws Exception {
        int groupId = 6;
        int studentId =34;

        mockMvc.perform(post("/group/profile/remove-student")
                        .with(csrf())
                        .param("groupId", String.valueOf(groupId))
                        .param("studentId", String.valueOf(studentId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/group/profile?id=6"))
                .andExpect(flash().attribute("success", "Student removed successfully!"));

        verify(mockGroupService).removeStudentFromGroup(groupId, studentId);
    }

    @Test
    @WithMockUser(authorities = {"TEACHER", "STUDENT"})
    void removeStudentFromGroup_ShouldGetForbidden_WhenUserAuthorityAsTeacherOrStudent() throws Exception {
        int groupId = 8;
        int studentId = 24;

        mockMvc.perform(post("/group/profile/remove-student")
                        .with(csrf())
                        .param("groupId", String.valueOf(groupId))
                        .param("studentId", String.valueOf(studentId)))
                .andExpect(status().isForbidden());

        verify(mockGroupService, never()).removeStudentFromGroup(groupId, studentId);
    }

    @Test
    @WithMockUser(authorities = {"TEACHER", "STUDENT"})
    void addStudentByEmail_ShouldGetForbidden_WhenUserAuthorityAsTeacherOrStudent() throws Exception {
        int groupId = 6;
        String studentEmail = "example@email.com";

        mockMvc.perform(post("/group/profile/add-student-by-email")
                        .with(csrf())
                        .param("groupId", String.valueOf(groupId))
                        .param("email", studentEmail))
                .andExpect(status().isForbidden());

        verify(mockGroupService, never()).addStudentByIdOrEmail(groupStudentForm);
    }

//    @Test
//    void addStudentByEmail_ShouldRedirectToGroupProfile_WhenAddedStudent() throws Exception {
//        int groupId = 6;
//        String studentEmail = "example@email.com";
//
//        mockMvc.perform(post("/group/profile/add-student-by-email")
//                        .with(csrf())
//                        .param("groupId", String.valueOf(groupId))
//                        .param("email", studentEmail))
//                .andExpect(status().is3xxRedirection())
//                .andExpect(redirectedUrl("/group/profile?id=6"))
//                .andExpect(flash().attribute("success", "Student added successfully!"));
//
//        verify(mockGroupService).addStudentByIdOrEmail(groupStudentForm);
//    }

}