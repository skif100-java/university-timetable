package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "courses", schema = "university")
public class Course {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "course_id")
	private Integer id;
	
	private String name;
	
	private String description;

	@ManyToMany
	@JoinTable(
			name = "teachers_courses", schema = "university",
			joinColumns = @JoinColumn(name = "course_id"),
			inverseJoinColumns = @JoinColumn(name = "teacher_id")
	)
	private List<Teacher> teachers = new ArrayList<>();

	@ManyToMany
	@JoinTable(
			name = "groups_courses", schema = "university",
			joinColumns = @JoinColumn(name = "course_id"),
			inverseJoinColumns = @JoinColumn(name = "group_id")
	)
	private List<Group> groups = new ArrayList<>();

	public Course(Integer id, String name, String description) {
		this.id = id;
		this.name = name;
		this.description = description;
	}
}
