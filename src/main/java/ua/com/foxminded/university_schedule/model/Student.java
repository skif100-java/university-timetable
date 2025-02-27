package ua.com.foxminded.university_schedule.model;

import jakarta.persistence.*;
import lombok.*;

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
}
