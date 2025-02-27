package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "teachers", schema = "university")
@PrimaryKeyJoinColumn(name = "teacher_id")
public class Teacher extends Person {

	private String degree;

	@ManyToMany
	@JoinTable(
			name = "teachers_courses", schema = "university",
			joinColumns = @JoinColumn(name = "teacher_id"),
			inverseJoinColumns = @JoinColumn(name = "course_id")
			)
	private List<Course> courses = new ArrayList<>();
	
	@OneToMany(mappedBy = "teacher")
	private List<Lesson> lessons = new ArrayList<>();

}
