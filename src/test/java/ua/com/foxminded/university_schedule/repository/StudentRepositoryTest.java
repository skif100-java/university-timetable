package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Student;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static ua.com.foxminded.university_schedule.model.enums.Role.STUDENT;
import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void findByGroup_ShouldReturnStudents_WhenGroupExists() {
        Group expectedGroup = new Group(3, "PH-06");
        Student expectedStudent = new Student("Charlie", "Davis", "charliedavis@example.com", STUDENT,
                "{bcrypt}$2a$10$oThQSti7mi8NkR8ewUoUi.y534iCutRu.4509yyyXdu0Fb97i7VwG");

        expectedStudent.setGroup(expectedGroup);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> resultPage = studentRepository.findByGroup(expectedGroup, pageable);
        List<Student> students = resultPage.getContent();
        assertThat(students).isNotEmpty().hasSize(1);

        assertEquals(expectedStudent.getGroup().getId(), students.get(0).getGroup().getId());
        assertEquals(expectedStudent.getGroup().getName(), students.get(0).getGroup().getName());
        assertEquals(expectedStudent.getFirstName(), students.get(0).getFirstName());
        assertEquals(expectedStudent.getLastName(), students.get(0).getLastName());
        assertEquals(expectedStudent.getEmail(), students.get(0).getEmail());
        assertEquals(expectedStudent.getRole(), students.get(0).getRole());
        assertEquals(expectedStudent.getPassword(), students.get(0).getPassword());
    }

    @Test
    void findByEmail_ShouldReturnStudent_WhenEmailExists() {
        Student expectedStudent = new Student("Charlie", "Davis", "charliedavis@example.com", STUDENT,
                "{bcrypt}$2a$10$oThQSti7mi8NkR8ewUoUi.y534iCutRu.4509yyyXdu0Fb97i7VwG");
        Optional<Student> foundStudent = studentRepository.findByEmail(expectedStudent.getEmail());

        assertTrue(foundStudent.isPresent());
        assertEquals(expectedStudent.getFirstName(), foundStudent.get().getFirstName());
        assertEquals(expectedStudent.getLastName(), foundStudent.get().getLastName());
        assertEquals(expectedStudent.getEmail(), foundStudent.get().getEmail());
        assertEquals(expectedStudent.getRole(), foundStudent.get().getRole());
        assertEquals(expectedStudent.getPassword(), foundStudent.get().getPassword());
    }

    @Test
    void findByGroupName_ShouldReturnListStudents_WhenStudentsExists() {
        String expectedGroupName = "MA-32";
        List<Student> expectedStudents = new ArrayList<>();
        expectedStudents.add(new Student("Alice", "Johnson", "alicejohnson@example.com", STUDENT,
                "{bcrypt}$2a$10$WIXnJNvwSXzA9JIH/aSYee/qmizujG/vTHYXg8Y4b2VQIUvFoVI2W"));
        expectedStudents.add(new Student("Ali", "John", "alijohn@example.com", STUDENT,
                "{bcrypt}$2a$10$yogeUkEMf1.MiMY.miOMZOuL2NY0ltfEpmPDuSAyR.G8nPFuGoFIy"));
        expectedStudents.add(new Student("Charly", "Chaplin", "charlychaplin@example.com", STUDENT,
                "{bcrypt}$2a$10$DXKrmCjdrfRQvFzAgFZL1OVJYJ27ikfe/bBLOO4TYqiEEW7uMpcDy"));

        List<Student> foundStudents = studentRepository.findByGroupName(expectedGroupName);

        assertThat(foundStudents).isNotEmpty()
                                 .hasSize(3);
        assertEquals(expectedStudents.get(0).getFirstName(), foundStudents.get(0).getFirstName());
        assertEquals(expectedStudents.get(0).getLastName(), foundStudents.get(0).getLastName());
        assertEquals(expectedStudents.get(0).getEmail(), foundStudents.get(0).getEmail());
        assertEquals(expectedStudents.get(0).getRole(), foundStudents.get(0).getRole());
        assertEquals(expectedStudents.get(0).getPassword(), foundStudents.get(0).getPassword());

        assertEquals(expectedStudents.get(1).getFirstName(), foundStudents.get(1).getFirstName());
        assertEquals(expectedStudents.get(1).getLastName(), foundStudents.get(1).getLastName());
        assertEquals(expectedStudents.get(1).getEmail(), foundStudents.get(1).getEmail());
        assertEquals(expectedStudents.get(1).getRole(), foundStudents.get(1).getRole());
        assertEquals(expectedStudents.get(1).getPassword(), foundStudents.get(1).getPassword());

        assertEquals(expectedStudents.get(2).getFirstName(), foundStudents.get(2).getFirstName());
        assertEquals(expectedStudents.get(2).getLastName(), foundStudents.get(2).getLastName());
        assertEquals(expectedStudents.get(2).getEmail(), foundStudents.get(2).getEmail());
        assertEquals(expectedStudents.get(2).getRole(), foundStudents.get(2).getRole());
        assertEquals(expectedStudents.get(2).getPassword(), foundStudents.get(2).getPassword());
    }

    @Test
    void findByGroupName_ShouldReturnEmptyList_WhenStudentsNotExists() {
        String expectedGroupName = "CS-42";

        List<Student> foundStudents = studentRepository.findByGroupName(expectedGroupName);
        assertThat(foundStudents).isEmpty();
    }
}
