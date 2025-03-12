package ua.com.foxminded.university_schedule.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "faculties", schema = "university")
public class Faculty {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "faculty_id")
	private Integer id;
	
	private String name;
	
	@OneToMany(mappedBy = "faculty")
	@ToString.Exclude
	private List<Group> groups = new ArrayList<>();

	public Faculty(Integer id, String name) {
		this.id = id;
		this.name = name;
	}
}
