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
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.service.CourseService;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.StudentService;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    void getAll_ShouldGetProfileForbidden_WhenUserAuthoritiesAsTeacher() throws Exception {
        mockMvc.perform(get("/group/profile/edit")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}