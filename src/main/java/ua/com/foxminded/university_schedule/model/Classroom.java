package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "classrooms", schema = "university")
public class Classroom {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "classroom_id")
	private Integer id;

	@Column(name = "name")
	private String name;

	@Column(name = "floor")
	private int floor;
	
	@OneToMany(mappedBy = "classroom")
	@JsonIgnore
	@ToString.Exclude
	private List<Lesson> lessons = new ArrayList<>();

	public Classroom(Integer id, String name, int floor) {
		this.id = id;
		this.name = name;
		this.floor = floor;
	}
}
