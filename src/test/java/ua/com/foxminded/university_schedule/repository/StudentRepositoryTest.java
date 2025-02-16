package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Student;

import static ua.com.foxminded.university_schedule.model.enums.Role.STUDENT;
import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void findByGroup_() {
        Group expectedGroup = new Group(1, "EN-11");
        Student expectedStudent = new Student("John", "Doe", "johndoe@example.com", "password123", STUDENT);
        expectedStudent.setGroup(expectedGroup);
        Student foundStudent = studentRepository.findByGroup(expectedGroup);
        assertEquals(expectedGroup.getId(), foundStudent.getGroup().getId());
        assertEquals(expectedGroup.getName(), foundStudent.getGroup().getName());
    }
}
