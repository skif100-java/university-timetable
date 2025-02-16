package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@ToString
@Table(name = "groups", schema = "university")

public class Group {

	public Group(Integer id, String name) {
		this.id = id;
		this.name = name;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "group_id")
	private Integer id;
	
	private String name;
	
	@OneToMany(mappedBy = "group")
	@ToString.Exclude
	private List<Student> students = new ArrayList<>();
	
	@ManyToOne
	@JoinColumn(name = "faculty_id")
	private Faculty faculty;
	
	@ManyToMany
	@JoinTable(
			name = "groups_courses", schema = "university",
			joinColumns = @JoinColumn(name = "group_id"),
			inverseJoinColumns = @JoinColumn(name = "course_id")
			)
	@ToString.Exclude
	private List<Course> courses = new ArrayList<>();
	
	@ManyToMany
	@JoinTable(
			name = "group_lessons", schema = "university",
			joinColumns = @JoinColumn(name = "group_id"),
			inverseJoinColumns = @JoinColumn(name = "lesson_id")
			)
	@ToString.Exclude
	private List<Lesson> lessons = new ArrayList<>();

}
