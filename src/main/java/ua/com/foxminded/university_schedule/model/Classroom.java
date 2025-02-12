package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "classrooms", schema = "university")
@Builder
@ToString
public class Classroom {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "classroom_id")
	private Integer id;

	@Column(name = "room_number")
	private int roomNumber;

	@Column(name = "floor")
	private int floor;
	
	@OneToMany(mappedBy = "classroom")
	@JsonIgnore
	@ToString.Exclude
	private List<Lesson> lessons = new ArrayList<>();

	@Override
	public String toString() {
		return "Classroom{" +
				"id=" + id +
				", roomNumber=" + roomNumber +
				", floor=" + floor +
				", lessons=" + lessons +
				'}';
	}
}
