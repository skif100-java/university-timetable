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

import java.util.List;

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
        Student expectedStudent = new Student("Charlie", "Davis", "charliedavis@example.com", "password123", STUDENT);

        expectedStudent.setGroup(expectedGroup);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> resultPage = studentRepository.findByGroup(expectedGroup, pageable);
        List<Student> students = resultPage.getContent();
        assertThat(students).isNotEmpty().hasSize(1);

        assertEquals(expectedGroup.getId(), students.get(0).getGroup().getId());
        assertEquals(expectedGroup.getName(), students.get(0).getGroup().getName());
    }
}
