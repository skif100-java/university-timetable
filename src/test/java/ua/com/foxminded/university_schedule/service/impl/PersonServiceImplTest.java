package ua.com.foxminded.university_schedule.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import ua.com.foxminded.university_schedule.convert.PersonDTOConverter;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.dto.UserRegisterDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.PasswordChangeException;
import ua.com.foxminded.university_schedule.model.Person;
import ua.com.foxminded.university_schedule.model.enums.Role;
import ua.com.foxminded.university_schedule.repository.PersonRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonServiceImplTest {

    @Mock
    private PersonRepository mockPersonRepository;

    @Mock
    private PersonDTOConverter mockPersonDTOConverter;

    @Mock
    private PasswordEncoder mockEncoder;

    @InjectMocks
    private PersonServiceImpl personServiceImpl;

    private Person person;
    private PersonDTO personDTO;
    private final int personId = 567;
    private final String personEmail = "jonsmith@example.com";
    private final String password = "s12345";

    @BeforeEach
    void setUp() {
        person = new Person();
        person.setId(personId);
        person.setEmail(personEmail);
        person.setPassword(password);

        personDTO = new PersonDTO();
        personDTO.setEmail(personEmail);
    }

    @Test
    void findByEmailAsDTO_ShouldReturnPersonDTO_WhenEmailExists() {
        when(mockPersonRepository.findByEmail(personEmail)).thenReturn(Optional.of(person));
        when(mockPersonDTOConverter.toPersonDTO(person)).thenReturn(personDTO);

        PersonDTO result = personServiceImpl.findByEmailAsDTO(personEmail);

        assertNotNull(result);
        assertEquals(person.getEmail(), result.getEmail());

        verify(mockPersonRepository).findByEmail(personEmail);
        verify(mockPersonDTOConverter).toPersonDTO(person);
    }

    @Test
    void findByEmailAsDTO_ShouldEntityAlreadyExistsException_WhenEmailDoesNotExists() {
        when(mockPersonRepository.findByEmail(personEmail)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> personServiceImpl.findByEmailAsDTO(personEmail));
        assertEquals("Person with " + personEmail + " not found.", exception.getMessage());

        verify(mockPersonRepository).findByEmail(personEmail);
        verify(mockPersonDTOConverter, never()).toPersonDTO(person);

    }

    @Test
    void update_ShouldSavedPerson_WhenPersonDoesNotExistsIntoDatabase() {
        when(mockPersonDTOConverter.toPerson(personDTO)).thenReturn(person);
        when(mockPersonRepository.findByEmail(personEmail)).thenReturn(Optional.empty());

        personServiceImpl.save(personDTO);

        verify(mockPersonDTOConverter).toPerson(personDTO);
        verify(mockPersonRepository).findByEmail(personEmail);
        verify(mockPersonRepository).save(person);
    }

    @Test
    void update_ShouldThrowEntityAlreadyExistsException_WhenPersonExistsIntoDatabase() {
        when(mockPersonDTOConverter.toPerson(personDTO)).thenReturn(person);
        when(mockPersonRepository.findByEmail(personEmail)).thenReturn(Optional.of(person));

        EntityAlreadyExistsException exception = assertThrows(EntityAlreadyExistsException.class,
                () -> personServiceImpl.save(personDTO));

        assertEquals("Person with " + personEmail + " already exists.", exception.getMessage());

        verify(mockPersonRepository).findByEmail(personEmail);
        verify(mockPersonRepository, never()).save(person);
    }

    @Test
    void save_ShouldSavedNewUserOnDataBase_WhenEmailDoesNotExistIntoDatabase() {
        UserRegisterDTO expectedUser = new UserRegisterDTO();
        expectedUser.setFirstName("Jon");
        expectedUser.setLastName("Li");
        expectedUser.setEmail("jonli@mail.com");
        expectedUser.setRole("STUDENT");
        expectedUser.setPassword("1234");
        expectedUser.setConfirmPassword("1234");

        when(mockPersonRepository.findByEmail(expectedUser.getEmail())).thenReturn(Optional.empty());
        when(mockEncoder.encode("1234")).thenReturn("encoderPassword");

        personServiceImpl.save(expectedUser);

        verify(mockPersonRepository).findByEmail("jonli@mail.com");
        verify(mockEncoder).encode("1234");

        ArgumentCaptor<Person> personCapture = ArgumentCaptor.forClass(Person.class);
        verify(mockPersonRepository).save(personCapture.capture());
        Person savedPerson = personCapture.getValue();

        assertEquals(expectedUser.getFirstName(), savedPerson.getFirstName());
        assertEquals(expectedUser.getLastName(), savedPerson.getLastName());
        assertEquals(expectedUser.getEmail(), savedPerson.getEmail());
        assertEquals(expectedUser.getRole(), String.valueOf(savedPerson.getRole()));
        assertEquals("encoderPassword", savedPerson.getPassword());
    }

    @Test
    void save_ShouldThrowEntityExist_WhenEmailExistIntoDatabase() {
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setFirstName("Jon");
        userRegisterDTO.setLastName("Smith");
        userRegisterDTO.setEmail("jonsmith@example.com");
        userRegisterDTO.setRole("STUDENT");
        userRegisterDTO.setPassword("1234");
        userRegisterDTO.setConfirmPassword("1234");

        when(mockPersonRepository.findByEmail(personEmail)).thenReturn(Optional.of(person));

        EntityAlreadyExistsException exception = assertThrows(EntityAlreadyExistsException.class,
        () -> personServiceImpl.save(userRegisterDTO));

        assertEquals("Person with " + personEmail + " already exists.", exception.getMessage());
        verify(mockPersonRepository).findByEmail(userRegisterDTO.getEmail());
        verify(mockPersonRepository, never()).save(person);
    }

    @Test
    void findByIdAsDTO_ShouldReturnPersonDTO_WhenPersonExists() {
        when(mockPersonRepository.findById(personId)).thenReturn(Optional.of(person));
        when(mockPersonDTOConverter.toPersonDTO(person)).thenReturn(personDTO);

        PersonDTO result = personServiceImpl.findByIdAsDTO(personId);

        assertNotNull(result);
        assertEquals(person.getEmail(), result.getEmail());

        verify(mockPersonRepository).findById(personId);
        verify(mockPersonDTOConverter).toPersonDTO(person);
    }

    @Test
    void findByIdAsDTO_ShouldThrowEntityNotFoundException_WhenPersonDoesNotExists() {
        when(mockPersonRepository.findById(personId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> personServiceImpl.findByIdAsDTO(personId));

        assertEquals("Person with ID " + personId + " not found.", exception.getMessage());

        verify(mockPersonRepository).findById(personId);
        verify(mockPersonDTOConverter, never()).toPersonDTO(person);
    }

    @Test
    void findAllAsDTO_ShouldReturnPageOfPerson_WhenPersonExists() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Person> persons = List.of(person);
        Page<Person> expectedPage = new PageImpl<>(persons, pageable, persons.size());

        when(mockPersonRepository.findAll(pageable)).thenReturn(expectedPage);
        when(mockPersonDTOConverter.toPersonDTO(person)).thenReturn(personDTO);

        Page<PersonDTO> recivedPage = personServiceImpl.findAllAsDTO(pageable);

        assertNotNull(recivedPage);
        assertEquals(expectedPage.getContent().get(0).getEmail(), recivedPage.getContent().get(0).getEmail());
        assertEquals(expectedPage.getTotalPages(), recivedPage.getTotalElements());
    }

    @Test
    void deleteById_ShouldDeletedPerson_WhenPersonExists() {
        when(mockPersonRepository.findById(personId)).thenReturn(Optional.of(person));

        personServiceImpl.deleteById(personId);

        verify(mockPersonRepository).findById(personId);
        verify(mockPersonRepository).deleteById(personId);
    }

    @Test
    void deleteById_ShouldThrowEntityNotFoundException_WhenPersonDoesNotExists() {
        when(mockPersonRepository.findById(personId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> personServiceImpl.deleteById(personId));

        assertEquals("Person with ID " + personId + " not found.", exception.getMessage());
        verify(mockPersonRepository).findById(personId);
        verify(mockPersonRepository, never()).deleteById(personId);
    }

    @Test
    void changePassword_ShouldUpdatedUser_WhenAllConditionsAreMet() {
        int id = 345;
        String oldPassword = "1234";
        String newPassword = "sd1245";
        String confirmPassword = "sd1245";

        Person expectedUser = new Person();
        expectedUser.setId(345);
        expectedUser.setFirstName("Jon");
        expectedUser.setLastName("Smith");
        expectedUser.setEmail("jonsmith@example.com");
        expectedUser.setRole(Role.valueOf("STUDENT"));
        expectedUser.setPassword("1234");

        when(mockPersonRepository.findById(id)).thenReturn(Optional.of(expectedUser));
        when(mockEncoder.matches(oldPassword, expectedUser.getPassword())).thenReturn(true);
        when(mockEncoder.matches(newPassword, expectedUser.getPassword())).thenReturn(false);
        when(mockEncoder.encode(newPassword)).thenReturn("encoderPassword");
        personServiceImpl.changePassword(id, oldPassword, newPassword, confirmPassword);

        ArgumentCaptor<Person> userCaptor = ArgumentCaptor.forClass(Person.class);
        verify(mockPersonRepository).save(userCaptor.capture());
        Person savedUser = userCaptor.getValue();

        assertEquals(expectedUser.getFirstName(), savedUser.getFirstName());
        assertEquals(expectedUser.getLastName(), savedUser.getLastName());
        assertEquals(expectedUser.getEmail(), savedUser.getEmail());
        assertEquals(expectedUser.getRole(), savedUser.getRole());
        assertEquals("encoderPassword", savedUser.getPassword());
    }

    @Test
    void changePassword_ShouldThrowException_WhenOldPasswordWrong() {
        String oldPassword = "1234";
        String newPassword = "sd1245";
        String confirmPassword = "sd1245";

        when(mockPersonRepository.findById(personId)).thenReturn(Optional.of(person));
        when(mockEncoder.matches(oldPassword, password)).thenReturn(false);

        PasswordChangeException exception = assertThrows(PasswordChangeException.class,
                () -> personServiceImpl.changePassword(personId, oldPassword, newPassword, confirmPassword));

        assertEquals("Incorrect old password.", exception.getMessage());
        verify(mockPersonRepository, never()).save(person);
    }

    @Test
    void changePassword_ShouldThrowException_WhenOldAndNewPasswordsAreSame() {
        String oldPassword = "s12345";
        String newPassword = "s12345";
        String confirmPassword = "s12345";

        when(mockPersonRepository.findById(personId)).thenReturn(Optional.of(person));
        when(mockEncoder.matches(oldPassword, password)).thenReturn(true);
        when(mockEncoder.matches(newPassword, password)).thenReturn(true);

        PasswordChangeException exception = assertThrows(PasswordChangeException.class,
                () -> personServiceImpl.changePassword(personId, oldPassword, newPassword, confirmPassword));

        assertEquals("The new password must be different.", exception.getMessage());
        verify(mockPersonRepository, never()).save(person);
    }

    @Test
    void changePassword_ShouldThrowException_WhenNewAndConfirmPasswordsAreNotSame() {
        String oldPassword = "s12345";
        String newPassword = "sd12345";
        String confirmPassword = "s2d12345";

        when(mockPersonRepository.findById(personId)).thenReturn(Optional.of(person));
        when(mockEncoder.matches(oldPassword, password)).thenReturn(true);
        when(mockEncoder.matches(newPassword, password)).thenReturn(false);

        PasswordChangeException exception = assertThrows(PasswordChangeException.class,
                () -> personServiceImpl.changePassword(personId, oldPassword, newPassword, confirmPassword));

        assertEquals("Passwords do not match.", exception.getMessage());
        verify(mockPersonRepository, never()).save(person);
    }
}