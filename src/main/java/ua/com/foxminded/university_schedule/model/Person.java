package ua.com.foxminded.university_schedule.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ua.com.foxminded.university_schedule.model.enums.Role;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "persons", schema = "university")
@Inheritance(strategy = InheritanceType.JOINED)
public class Person implements Serializable {

	public Person(String firstName, String lastName, String email) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
	}

	@Serial
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "person_id")
	private Integer id;
	
	private String firstName;
	private String lastName;
	private String email;

	@Enumerated(EnumType.STRING)
	private Role role;
	private String password;

	public Person(String firstName, String lastName, String email, Role role, String password) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.role = role;
		this.password = password;
	}
}
