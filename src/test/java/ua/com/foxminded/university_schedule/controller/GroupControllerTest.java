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
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.PersonService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser(authorities = {"ADMIN"})
@WebMvcTest(GroupController.class)
@Import(SecurityConfiguration.class)
class GroupControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private GroupService mockGroupService;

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
    void get_ShouldReturnDetailsView_WhenIdIsGiven() throws Exception {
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

        when(mockGroupService.findByIdAsDTO(groupId)).thenReturn(groupDTO);

        mockMvc.perform(get("/group/get")
                .param("id", String.valueOf(groupId)))
                .andExpect(status().isOk())
                .andExpect(view().name("group-details"))
                .andExpect(model().attributeExists("groupDetails"))
                .andExpect(model().attribute("groupDetails", groupDTO));

        verify(mockGroupService).findByIdAsDTO(groupId);
    }

    @Test
    @WithMockUser(authorities = {"TEACHER"})
    void getAll_ShouldGetForbidden_WhenUserAuthoritiesAsTeacher() throws Exception {
        mockMvc.perform(get("/group")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}