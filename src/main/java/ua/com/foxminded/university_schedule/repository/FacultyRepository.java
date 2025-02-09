package ua.com.foxminded.university_schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.com.foxminded.university_schedule.model.Faculty;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Integer> {
}
