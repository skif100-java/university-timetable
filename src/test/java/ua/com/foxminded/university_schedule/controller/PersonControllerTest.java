package ua.com.foxminded.university_schedule.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.PersonService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@WithMockUser(username = "mood@example.com", roles = {"ADMIN"})
@WebMvcTest(PersonController.class)
class PersonControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private PasswordEncoder encoder;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void getProfileAll_ShouldReturnPersonsView_WhenPageIsRequest() throws Exception {
        PersonDTO personDTO1 = PersonDTO.builder()
                .firstName("Josh")
                .lastName("Smith")
                .email("joshsmith@email.com")
                .build();
        PersonDTO personDTO2 = PersonDTO.builder()
                .firstName("Anna")
                .lastName("Smith")
                .email("annasmith@email.com")
                .build();

        Pageable pageable = PageRequest.of(0, 10);

        when(mockPersonService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(List.of(personDTO1, personDTO2)));

        mockMvc.perform(get("/person")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("person"))
                .andExpect(model().attributeExists("persons", "totalPages", "sizePage", "currentPage"))
                .andExpect(model().attribute("persons", hasSize(2)));

    }

    @Test
    void getProfileId_ShouldReturnDetailsView_WhenIdIsGiven() throws Exception {
        int personId = 7;

        PersonDTO personDTO = PersonDTO.builder()
                .id(7)
                .firstName("Josh")
                .lastName("Smith")
                .email("joshsmith@email.com")
                .build();
        when(mockPersonService.findByIdAsDTO(personId)).thenReturn(personDTO);

        mockMvc.perform(get("/person/profile")
                        .param("id", String.valueOf(personId)))
                .andExpect(status().isOk())
                .andExpect(view().name("person-details"))
                .andExpect(model().attributeExists("personDetails"))
                .andExpect(model().attribute("personDetails", personDTO));

        verify(mockPersonService).findByIdAsDTO(personId);
    }
}