package ua.com.foxminded.university_schedule.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ua.com.foxminded.university_schedule.convert.PersonDTOConverter;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Person;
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

    @InjectMocks
    private PersonServiceImpl personServiceImpl;

    private Person person;
    private PersonDTO personDTO;
    private final int personId = 567;
    private final String personEmail = "jonsmith@example.com";

    @BeforeEach
    void setUp() {
        person = new Person();
        person.setId(personId);
        person.setEmail(personEmail);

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

        EntityAlreadyExistsException exception = assertThrows(EntityAlreadyExistsException.class,
                () -> personServiceImpl.findByEmailAsDTO(personEmail));
        assertEquals("Person with " + personEmail + " already exists.", exception.getMessage());

        verify(mockPersonRepository).findByEmail(personEmail);
        verify(mockPersonDTOConverter, never()).toPersonDTO(person);

    }

    @Test
    void save_ShouldSavedPerson_WhenPersonDoesNotExistsIntoDatabase() {
        when(mockPersonDTOConverter.toPerson(personDTO)).thenReturn(person);
        when(mockPersonRepository.findByEmail(personEmail)).thenReturn(Optional.empty());

        personServiceImpl.save(personDTO);

        verify(mockPersonDTOConverter).toPerson(personDTO);
        verify(mockPersonRepository).findByEmail(personEmail);
        verify(mockPersonRepository).save(person);
    }

    @Test
    void save_ShouldThrowEntityAlreadyExistsException_WhenPersonExistsIntoDatabase() {
        when(mockPersonDTOConverter.toPerson(personDTO)).thenReturn(person);
        when(mockPersonRepository.findByEmail(personEmail)).thenReturn(Optional.of(person));

        EntityAlreadyExistsException exception = assertThrows(EntityAlreadyExistsException.class,
                () -> personServiceImpl.save(personDTO));

        assertEquals("Person with " + personEmail + " already exists.", exception.getMessage());

        verify(mockPersonRepository).findByEmail(personEmail);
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
    void deleteById_ShouldGetDeletedPerson_WhenPersonIsExists() {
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
}