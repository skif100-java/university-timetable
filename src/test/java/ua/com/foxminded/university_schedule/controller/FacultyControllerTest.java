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
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.service.FacultyService;
import ua.com.foxminded.university_schedule.service.PersonService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser(authorities = {"ADMIN"})
@WebMvcTest(FacultyController.class)
@Import(SecurityConfiguration.class)
class FacultyControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private FacultyService mockFacultyService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAll_ShouldReturnFacultiesView_WhenPageIsRequest() throws Exception {
        GroupDTO groupDTO1 = GroupDTO.builder().name("SA-34").build();
        GroupDTO groupDTO2 = GroupDTO.builder().name("HQ-60").build();
        GroupDTO groupDTO3 = GroupDTO.builder().name("JJ-21").build();

        FacultyDTO facultyDTO1 = FacultyDTO.builder().name("Engineering").groupsDTO(List.of(groupDTO1, groupDTO2)).build();
        FacultyDTO facultyDTO2 = FacultyDTO.builder().name("Chemistry").groupsDTO(List.of(groupDTO3)).build();

        Pageable pageable = PageRequest.of(0, 10);

        when(mockFacultyService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(facultyDTO1, facultyDTO2)));

        mockMvc.perform(get("/faculty")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("faculty"))
                .andExpect(model().attributeExists("faculties", "totalPages", "sizePage", "currentPage"))
                .andExpect(model().attribute("faculties", hasSize(2)));
    }

    @Test
    void getId_ShouldReturnDetailsView_WhenIdIsGiven() throws Exception {
        int facultyId = 2;
        GroupDTO groupDTO1 = GroupDTO.builder().name("SA-34").build();
        GroupDTO groupDTO2 = GroupDTO.builder().name("HQ-60").build();

        FacultyDTO facultyDTO = FacultyDTO.builder().id(2).name("Engineering").groupsDTO(List.of(groupDTO1, groupDTO2)).build();

        when(mockFacultyService.findByIdAsDTO(facultyId)).thenReturn(facultyDTO);

        mockMvc.perform(get("/faculty/get")
                .param("id", String.valueOf(facultyId)))
                .andExpect(status().isOk())
                .andExpect(view().name("faculty-details"))
                .andExpect(model().attributeExists("facultyDetails"))
                .andExpect(model().attribute("facultyDetails", facultyDTO));

        verify(mockFacultyService).findByIdAsDTO(facultyId);
    }

    @Test
    @WithMockUser(authorities = "{STUFF}")
    void getAll_ShouldGetForbidden_WhenUserHasRoleStuff() throws Exception {
        mockMvc.perform(get("/faculty")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}