package ua.com.foxminded.university_schedule.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import ua.com.foxminded.university_schedule.model.enums.LessonType;

@Data
@Entity
@Table(name = "lessons", schema = "university")
public class Lesson {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private LessonType type;
	
	private LocalDateTime startTime;
	private LocalDateTime endTime;
	
	@ManyToOne
	@JoinColumn(name = "teacher_id")
	private Teacher teacher;
	
	@ManyToMany(mappedBy = "lessons")
	private List<Group> groups = new ArrayList<>();
	
	@ManyToOne
	@JoinColumn(name = "class_room_id")
	private Classroom classroom;

}
