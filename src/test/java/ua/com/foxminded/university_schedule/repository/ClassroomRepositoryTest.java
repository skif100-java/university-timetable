package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Classroom;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ClassroomRepositoryTest {

    @Autowired
    private ClassroomRepository classroomRepository;

    @Test
    void findByName_ShouldReturnClassroom_WhenClassroomExists() {
        Classroom expectedClassroom = new Classroom(3, "C201", 2);

        Optional<Classroom> foundClassroom = classroomRepository.findByName(expectedClassroom.getName());
        assertTrue(foundClassroom.isPresent());

        assertEquals(expectedClassroom.getId(), foundClassroom.get().getId());
        assertEquals(expectedClassroom.getName(), foundClassroom.get().getName());
        assertEquals(expectedClassroom.getFloor(), foundClassroom.get().getFloor());
    }

    @Test
    void findByName_ShouldReturnEmptyClassroom_WhenClassroomNotExists() {
        Classroom expectedClassroom = new Classroom(45, "M761", 7);

        Optional<Classroom> foundClassroom = classroomRepository.findByName(expectedClassroom.getName());
        assertTrue(foundClassroom.isEmpty());
    }
}