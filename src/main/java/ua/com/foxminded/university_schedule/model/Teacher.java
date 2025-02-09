package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.*;
//import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "teachers", schema = "university")
@PrimaryKeyJoinColumn(name = "teacher_id")
public class Teacher extends Person {
	
	@ManyToMany
	@JoinTable(
			name = "teachers_courses", schema = "university",
			joinColumns = @JoinColumn(name = "teacher_id"),
			inverseJoinColumns = @JoinColumn(name = "course_id")
			)
	private List<Course> courses = new ArrayList<>();
	
	private String dergee;
	
	@OneToMany(mappedBy = "teacher")
	private List<Lesson> lessons = new ArrayList<>();

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + Objects.hash(courses, dergee, lessons);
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
		return Objects.equals(courses, other.courses) && Objects.equals(dergee, other.dergee)
				&& Objects.equals(lessons, other.lessons);
	}

}
