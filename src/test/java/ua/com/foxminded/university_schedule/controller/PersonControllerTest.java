package ua.com.foxminded.university_schedule.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.security.access.AccessDeniedException;
import ua.com.foxminded.university_schedule.config.SecurityConfiguration;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.dto.UserRegisterDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.model.Person;
import ua.com.foxminded.university_schedule.model.enums.Role;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@WithMockUser(authorities = {"ADMIN"})
@WebMvcTest(PersonController.class)
@Import(SecurityConfiguration.class)
class PersonControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private PasswordEncoder encoder;

    @MockitoBean
    private GroupService groupService;

    @Autowired
    private MockMvc mockMvc;

    private CustomUserDetails customUserDetails;
    private Authentication auth;

    @BeforeEach
    void setUp() {
        Person person = new Person();
        person.setId(7);
        person.setFirstName("Josh");
        person.setLastName("Smith");
        person.setEmail("joshsmith@mail.com");
        person.setPassword("password");
        person.setRole(Role.valueOf("ADMIN"));

        customUserDetails = new CustomUserDetails(person);
        auth = new UsernamePasswordAuthenticationToken(customUserDetails,
                customUserDetails.getPassword(),
                customUserDetails.getAuthorities());
    }

    @Test
    void getAll_ShouldReturnPersonsView_WhenPageIsRequest() throws Exception {
        PersonDTO personDTO1 = PersonDTO.builder()
                .firstName("Josh")
                .lastName("Smith")
                .email("joshsmith@mail.com")
                .build();
        PersonDTO personDTO2 = PersonDTO.builder()
                .firstName("Anna")
                .lastName("Smith")
                .email("annasmith@mail.com")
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
    void getProfile_ShouldReturnDetailsView_WhenIdIsGiven() throws Exception {
        int personId = 7;

        PersonDTO personDTO = PersonDTO.builder()
                .id(7)
                .firstName("Josh")
                .lastName("Smith")
                .email("joshsmith@mail.com")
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

    @Test
    void editProfileForm_ShouldReturnEditForm_WhenUserHasAccess() throws Exception {
        int personId = 34;

        PersonDTO personDTO = PersonDTO.builder()
                .id(personId)
                .firstName("Josh")
                .lastName("Smith")
                .email("joshsmith@mail.com")
                .build();
        when(mockPersonService.findByIdAsDTO(personId)).thenReturn(personDTO);

        mockMvc.perform(get("/person/profile/edit")
                .param("id", String.valueOf(personId))
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("userEditProfile"))
                .andExpect(model().attributeExists("personDTO"))
                .andExpect(model().attribute("personDTO", personDTO));

        verify(mockPersonService).checkEditAccess((personDTO.getId()), (customUserDetails));
        verify(mockPersonService).findByIdAsDTO(personId);
    }

    @Test
    void updateProfile_ShouldRedirectToProfile_WhenValidDataProvided() throws Exception {

        PersonDTO personDTO = PersonDTO.builder()
                .id(7)
                .firstName("Josh")
                .lastName("Smith")
                .email("joshsmith@mail.com")
                .role("ADMIN")
                .build();

        MockHttpServletRequestBuilder requestBuilder = post("/person/profile/edit")
                .param("id", "7")
                .flashAttr("personDTO", personDTO)
                .with(csrf())
        .with(authentication(auth));

        mockMvc.perform(requestBuilder)
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/person/profile/edit?id=7"));

        verify(mockPersonService).checkEditAccess(personDTO.getId(), customUserDetails);
        verify(mockPersonService).update(personDTO);
    }

    @Test
    void showChangePasswordForm_ShouldReturnPasswordForm_WhenUserHasAccess() throws Exception {
        int personId = 7;

        mockMvc.perform(get("/person/change-password")
                        .param("id", String.valueOf(personId))
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("change-password"))
                .andExpect(model().attributeExists("personId"))
                .andExpect(model().attribute("personId", personId));

        verify(mockPersonService).findByIdAsDTO(personId);
    }

    @Test
    void showChangePasswordForm_ShouldReturnError_WhenAccessIsDenied() throws Exception {
        int personId = 7;

        doThrow(new AccessDeniedException("You are not allowed to edit another user's profile."))
                .when(mockPersonService).checkEditAccess(personId, customUserDetails);

        mockMvc.perform(get("/person/change-password")
                        .param("id", String.valueOf(personId))
                        .with(authentication(auth)))
                .andExpect(status().isForbidden());
    }

    @Test
    void changePassword_ShouldRedirectWithSuccess_WhenValidPasswordsProvided() throws Exception {
        int personId = 7;
        String oldPassword = "oldPassword";
        String newPassword = "newPassword";
        String confirmPassword = "newPassword";

        mockMvc.perform(post("/person/change-password")
                        .param("id", String.valueOf(personId))
                        .param("oldPassword", oldPassword)
                        .param("newPassword", newPassword)
                        .param("confirmPassword", confirmPassword)
                        .with(csrf())
                .with(authentication(auth)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/person/profile?id=7"));

        verify(mockPersonService).checkEditAccess(personId, customUserDetails);
        verify(mockPersonService).changePassword(personId, oldPassword, newPassword, confirmPassword);
    }

    @Test
    void showCreateForm_ShouldReturnCreateForm_WhenUserHasAccess() throws Exception {
        mockMvc.perform(get("/person/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("user-register"))
                .andExpect(model().attributeExists("userRegisterDTO"));
    }

    @Test
    void showCreateForm_ShouldRedirectWithSuccess_WhenValidUserProvided() throws Exception {
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setFirstName("John");
        userRegisterDTO.setLastName("Doe");
        userRegisterDTO.setEmail("john.doe@mail.com");
        userRegisterDTO.setPassword("password123");
        userRegisterDTO.setConfirmPassword("password123");
        userRegisterDTO.setRole("STUDENT");

        mockMvc.perform(post("/person/create")
                        .flashAttr("userRegisterDTO", userRegisterDTO)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/person/create"))
                .andExpect(flash().attributeExists("success"));

        verify(mockPersonService).save(userRegisterDTO);
    }
    @Test
    void createUser_ShouldRedirectWithError_WhenEmailAlreadyExists() throws Exception {
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setFirstName("John");
        userRegisterDTO.setLastName("Doe");
        userRegisterDTO.setEmail("existing@mail.com");
        userRegisterDTO.setPassword("password123");
        userRegisterDTO.setConfirmPassword("password123");
        userRegisterDTO.setRole("STUDENT");


        doThrow(new EntityAlreadyExistsException("Person", "existing@mail.com"))
                .when(mockPersonService).save(userRegisterDTO);


        mockMvc.perform(post("/person/create")
                        .flashAttr("userRegisterDTO", userRegisterDTO)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/person/create"))
                .andExpect(flash().attributeExists("error"));

        verify(mockPersonService).save(userRegisterDTO);
    }

    @Test
    void createUser_ShouldRequireCsrfToken() throws Exception {
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setFirstName("John");
        userRegisterDTO.setLastName("Doe");
        userRegisterDTO.setEmail("john.doe@mail.com");
        userRegisterDTO.setPassword("password123");
        userRegisterDTO.setConfirmPassword("password123");
        userRegisterDTO.setRole("STUDENT");

        mockMvc.perform(post("/person/create")
                .flashAttr("userRegisterDTO", userRegisterDTO))
                .andExpect(status().isForbidden());
        verify(mockPersonService, never()).save(userRegisterDTO);
    }

    @Test
    @WithAnonymousUser
    void getAll_ShouldRedirectToLogin_WhenNoUserAuthenticated() throws Exception {
        mockMvc.perform(get("/person")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void deleteById_ShouldRedirectToPersonPage_WhenIdCorrect() throws Exception {
        int personId = 3;

        mockMvc.perform(post("/person/profile/delete")
                .param("id", String.valueOf(personId))
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/person"))
                .andExpect(flash().attribute("success", "User deleted successfully!"));
    }

    @Test
    void deleteById_ShouldBadRequest_WhenInvalidId() throws Exception {

        mockMvc.perform(post("/person/profile/delete")
                        .param("idInvalid", "idInvalid")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = {"STUDENT", "TEACHER", "STUFF"})
    void deleteById_ShouldGetForbidden_WhenUserAuthorizedNotAdmin() throws Exception {
        int personId = 8;

        mockMvc.perform(post("/person/profile/delete")
                .param("id", String.valueOf(personId))
                .with(csrf()))
                .andExpect(status().isForbidden());
    }
}