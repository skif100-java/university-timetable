package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "courses", schema = "university")
public class Course {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "course_id")
	private Integer id;
	
	private String name;
	
	private String description;
	
	@ManyToMany(mappedBy = "courses")
	@ToString.Exclude
	private List<Teacher> teachers = new ArrayList<>();
	
	@ManyToMany(mappedBy = "courses")
	@ToString.Exclude
	private List<Group> groups = new ArrayList<>();

	public Course(Integer id, String name, String description) {
		this.id = id;
		this.name = name;
		this.description = description;
	}
}
