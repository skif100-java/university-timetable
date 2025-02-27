package ua.com.foxminded.university_schedule.convert;

import org.springframework.context.annotation.Lazy;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.enums.LessonType;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LessonsDTOConverter implements Converter<Lesson, LessonDTO> {

    private final TeacherToPersonDTOConverter teacherToPersonDTOConverter;
    private final ClassroomDTOConverter classroomDTOConverter;
    private final GroupDTOConverter groupDTOConverter;
    private final PersonDTOToTeacher personDTOToTeacher;
    private final CourseDTOConverter courseDTOConverter;

    public LessonsDTOConverter(TeacherToPersonDTOConverter teacherToPersonDTOConverter,
                               ClassroomDTOConverter classroomDTOConverter,
                               @Lazy GroupDTOConverter groupDTOConverter,
                               PersonDTOToTeacher personDTOToTeacher,
                               CourseDTOConverter courseDTOConverter) {
        this.teacherToPersonDTOConverter = teacherToPersonDTOConverter;
        this.classroomDTOConverter = classroomDTOConverter;
        this.groupDTOConverter = groupDTOConverter;
        this.personDTOToTeacher = personDTOToTeacher;
        this.courseDTOConverter = courseDTOConverter;
    }

    public Lesson convert(LessonDTO lessonDTO) {
        Lesson lesson = new Lesson();
        lesson.setType(LessonType.valueOf(lessonDTO.getTypeLesson()));
        lesson.setStartTime(lessonDTO.getStartTime());
        lesson.setEndTime(lessonDTO.getEndTime());
        lesson.setTeacher(personDTOToTeacher.convert(lessonDTO.getPersonDTO()));
        lesson.setClassroom(classroomDTOConverter.convert(lessonDTO.getClassroomDTO()));
        lesson.setCourse(courseDTOConverter.convert(lessonDTO.getCourseDTO()));
        return  lesson;
    }

    @Override
    public LessonDTO convert(Lesson lesson) {
        LessonDTO lessonDTOs = new LessonDTO();
        lessonDTOs.setId(lesson.getId());
        lessonDTOs.setTypeLesson(lesson.getType().name());
        lessonDTOs.setStartTime(lesson.getStartTime());
        lessonDTOs.setEndTime(lesson.getEndTime());
        lessonDTOs.setPersonDTO(teacherToPersonDTOConverter.convert(lesson.getTeacher()));
        lessonDTOs.setClassroomDTO(classroomDTOConverter.convert(lesson.getClassroom()));
        lessonDTOs.setGroupsDTO(groupDTOConverter.convertGroups(lesson.getGroups()));
        lessonDTOs.setCourseDTO(courseDTOConverter.convert(lesson.getCourse()));
        return lessonDTOs;
    }

    public List<LessonDTO> convertLessons(List<Lesson> lessons) {
        return lessons.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
