package ua.com.foxminded.university_schedule.model;


import java.util.Objects;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ua.com.foxminded.university_schedule.model.enums.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "students", schema = "university")
@PrimaryKeyJoinColumn(name = "student_id")
public class Student extends Person {

	@ManyToOne
	@JoinColumn(name = "group_id")
	private Group group;

	public Student(String firstName, String lastName, String email, String password, Role role) {
		super(firstName, lastName, email, password, role);
	}


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + Objects.hash(group);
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
		Student other = (Student) obj;
		return Objects.equals(group, other.group);
	}
	
}
