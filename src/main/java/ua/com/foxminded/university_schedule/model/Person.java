package ua.com.foxminded.university_schedule.model;

import jakarta.persistence.*;
import lombok.Data;
import ua.com.foxminded.university_schedule.model.enums.Role;

@Data
@Entity
@Table(name = "persons", schema = "university")
@Inheritance(strategy = InheritanceType.JOINED)
public class Person {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String firstName;
	private String lastName;
	private String email;
	private Role role;
	private String password;
}
