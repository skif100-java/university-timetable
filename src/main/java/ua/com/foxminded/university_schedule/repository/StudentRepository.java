package ua.com.foxminded.university_schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Student;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {

    Student findByGroup(Group group);

    Optional<Student> findByEmail(String email);
}
