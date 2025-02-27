package ua.com.foxminded.university_schedule.model;

import jakarta.persistence.*;
import lombok.*;
import ua.com.foxminded.university_schedule.model.enums.Role;

@Data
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
}
