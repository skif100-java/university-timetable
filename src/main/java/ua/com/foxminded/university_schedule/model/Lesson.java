package ua.com.foxminded.university_schedule.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import ua.com.foxminded.university_schedule.model.enums.LessonType;

@Data
@Entity
@Table(name = "lessons", schema = "university")
public class Lesson {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "lesson_id")
	private Integer id;

	@Enumerated(EnumType.STRING)
	private LessonType type;
	
	private LocalDateTime startTime;
	private LocalDateTime endTime;
	
	@ManyToOne
	@JoinColumn(name = "teacher_id")
	@ToString.Exclude
	private Teacher teacher;
	
	@ManyToMany(mappedBy = "lessons")
	@ToString.Exclude
	private List<Group> groups = new ArrayList<>();
	
	@ManyToOne
	@JoinColumn(name = "classroom_id")
	private Classroom classroom;

	@ManyToOne
	@JoinColumn(name = "course_id")
	private Course course;
}
