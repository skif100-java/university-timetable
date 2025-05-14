package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Person;

import static org.junit.jupiter.api.Assertions.*;
import static ua.com.foxminded.university_schedule.model.enums.Role.STUDENT;

import java.util.Optional;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PersonRepositoryTest {

    @Autowired
    private PersonRepository personRepository;

    @Test
    void findByEmail_ShouldReturnPerson_WhenEmailExists() {
        Person expectedPerson = new Person("John", "Doe", "johndoe@example.com", STUDENT,
                "{bcrypt}$2a$10$zIfznvIhDBabRalWlf7cRe34Lxwv7Kkv3Rs215Bq1Y62UfKjA1RgS");
        Optional<Person> foundPerson = personRepository.findByEmail(expectedPerson.getEmail());

        assertTrue(foundPerson.isPresent());
        assertEquals(expectedPerson.getFirstName(), foundPerson.get().getFirstName());
        assertEquals(expectedPerson.getLastName(), foundPerson.get().getLastName());
        assertEquals(expectedPerson.getEmail(), foundPerson.get().getEmail());
        assertEquals(expectedPerson.getRole(), foundPerson.get().getRole());
        assertEquals(expectedPerson.getPassword(), foundPerson.get().getPassword());
    }

    @Test
    void findByEmail_ShouldReturnEmptyPerson_WhenEmailNotExists() {
        String expectedEmail = "emptymail@example.com";
        Optional<Person> foundPerson = personRepository.findByEmail(expectedEmail);
        assertTrue(foundPerson.isEmpty());
    }
}
