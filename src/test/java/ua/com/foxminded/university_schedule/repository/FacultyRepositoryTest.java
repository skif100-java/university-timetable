package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Faculty;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FacultyRepositoryTest {

    @Autowired
    private FacultyRepository facultyRepository;

    @Test
    void findByName_ShouldReturnFaculty_WhenFacultyExists() {
        Faculty expectedFaculty = new Faculty(1, "Engineering");

        Optional<Faculty> foundFaculty = facultyRepository.findByName(expectedFaculty.getName());
        assertTrue(foundFaculty.isPresent());
        assertEquals(expectedFaculty.getId(), foundFaculty.get().getId());
        assertEquals(expectedFaculty.getName(), foundFaculty.get().getName());
    }

    @Test
    void findByName_ShouldReturnEmptyFaculty_WhenFacultyNotExists() {
        Faculty expectedFaculty = new Faculty(34, "Philosophy");

        Optional<Faculty> foundFaculty = facultyRepository.findByName(expectedFaculty.getName());
        assertTrue(foundFaculty.isEmpty());
    }
}