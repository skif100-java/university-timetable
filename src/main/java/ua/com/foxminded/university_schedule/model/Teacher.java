package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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


	@ManyToMany(mappedBy = "teachers")
	@ToString.Exclude
	private List<Course> courses = new ArrayList<>();
	
	@OneToMany(mappedBy = "teacher")
	private List<Lesson> lessons = new ArrayList<>();

	public Teacher(Integer id, String firstName, String lastName, String email, Role role, String password, String degree) {
		super(id, firstName, lastName, email, role, password);
		this.degree = degree;
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Teacher teacher)) return false;
		if (!super.equals(o)) return false;
		return Objects.equals(degree, teacher.degree) && Objects.equals(courses, teacher.courses) && Objects.equals(lessons, teacher.lessons);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), degree, courses, lessons);
	}
}
