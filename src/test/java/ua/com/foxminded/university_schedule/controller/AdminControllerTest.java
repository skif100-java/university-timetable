package ua.com.foxminded.university_schedule.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.com.foxminded.university_schedule.config.SecurityConfiguration;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.model.Person;
import ua.com.foxminded.university_schedule.model.enums.Role;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(AdminController.class)
@Import(SecurityConfiguration.class)
class AdminControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private GroupService groupService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void showAdminDashboard_ShouldReturnDashboard_WhenValidAdmin() throws Exception {
        Person person = new Person();
        person.setId(7);
        person.setFirstName("Josh");
        person.setLastName("Smith");
        person.setEmail("joshsmith@mail.com");
        person.setPassword("password");
        person.setRole(Role.valueOf("ADMIN"));

        CustomUserDetails customUserDetails = new CustomUserDetails(person);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                customUserDetails,
                customUserDetails.getPassword(),
                customUserDetails.getAuthorities()
        );

        PersonDTO personDTO = PersonDTO.builder()
                .id(7)
                .firstName("Josh")
                .lastName("Smith")
                .email("joshsmith@mail.com")
                .role("ADMIN")
                .build();

        when(mockPersonService.findByEmailAsDTO(("joshsmith@mail.com"))).thenReturn(personDTO);

        mockMvc.perform(get("/admin/dashboard")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("adminDashboard"))
                .andExpect(model().attributeExists("personDTO"))
                .andExpect(model().attribute("personDTO", personDTO));

        verify(mockPersonService).findByEmailAsDTO(("joshsmith@mail.com"));
    }

    @Test
    void showAdminDashboard_ShouldReturnForbidden_WhenUserIsNotAdmin() throws Exception {

        Person person = new Person();
        person.setId(7);
        person.setFirstName("Swift");
        person.setLastName("Janis");
        person.setEmail("janisswift@example.com");
        person.setPassword("password");
        person.setRole(Role.valueOf("STUDENT"));

        CustomUserDetails userDetails = new CustomUserDetails(person);
        Authentication auth = new UsernamePasswordAuthenticationToken(userDetails,
                                        userDetails.getUsername(),
                                        userDetails.getAuthorities());

        mockMvc.perform(get("/admin/dashboard").with(authentication(auth)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"TEACHER"})
    void showAdminDashboard_ShouldGetForbidden_WhenUserAuthoritiesAsTeacher() throws Exception {
        mockMvc.perform(get("/admin/dashboard")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUFF"})
    void showAdminDashboard_ShouldGetForbidden_WhenUserAuthoritiesAsStuff() throws Exception {
        mockMvc.perform(get("/admin/dashboard")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT"})
    void showAdminDashboard_ShouldGetForbidden_WhenUserAuthoritiesAsStudent() throws Exception {
        mockMvc.perform(get("/admin/dashboard")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAnonymousUser
    void showAdminDashboard_ShouldRedirectToLogin_WhenNoUserAuthenticated() throws Exception {
        mockMvc.perform(get("/admin/dashboard")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }
}