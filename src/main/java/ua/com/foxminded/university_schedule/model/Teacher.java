package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ua.com.foxminded.university_schedule.model.enums.Role;

@Getter
@Setter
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

	public Teacher(String firstName, String lastName, String degree, String email, String password, Role role) {
		super(firstName, lastName, email, password, role);
		this.degree = degree;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + Objects.hash(courses, degree, lessons);
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		Teacher other = (Teacher) obj;
		return Objects.equals(courses, other.courses) && Objects.equals(degree, other.degree)
				&& Objects.equals(lessons, other.lessons);
	}

}
