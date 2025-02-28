package ua.com.foxminded.university_schedule.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Student;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {

    Page<Student> findByGroup(Group group, Pageable pageable);

    Optional<Student> findByEmail(String email);

    @Query("SELECT s FROM Student s JOIN s.group g WHERE g.name = :groupName")
    List<Student> findByGroupName(@Param ("groupName") String groupName);
}
