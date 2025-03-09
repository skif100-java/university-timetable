package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.*;
import ua.com.foxminded.university_schedule.model.enums.Role;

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
//
//	public Teacher(String firstName, String lastName, String email, Role role, String password, String degree) {
//		super(firstName, lastName, email, role, password);
//		this.degree = degree;
//	}

	public Teacher(Integer id, String firstName, String lastName, String email, Role role, String password, String degree) {
		super(id, firstName, lastName, email, role, password);
		this.degree = degree;
	}
}
