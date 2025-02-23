package ua.com.foxminded.university_schedule.convert;

import org.springframework.context.annotation.Lazy;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.model.Lesson;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LessonsDTOConverter implements Converter<Lesson, LessonDTO> {

    private final TeacherToPersonDTOConverter teacherToPersonDTOConverter;
    private final ClassroomDTOConverter classroomDTOConverter;
    private final GroupDTOConverter groupDTOConverter;

    public LessonsDTOConverter(TeacherToPersonDTOConverter teacherToPersonDTOConverter,
                               ClassroomDTOConverter classroomDTOConverter,
                               @Lazy GroupDTOConverter groupDTOConverter) {
        this.teacherToPersonDTOConverter = teacherToPersonDTOConverter;
        this.classroomDTOConverter = classroomDTOConverter;
        this.groupDTOConverter = groupDTOConverter;
    }

    @Override
    public LessonDTO convert(Lesson lesson) {
        LessonDTO lessonDTOs = new LessonDTO();
        lessonDTOs.setId(lesson.getId());
        lessonDTOs.setTypeLesson(lesson.getType().name());
        lessonDTOs.setStartTime(lesson.getStartTime());
        lessonDTOs.setEndTime(lesson.getEndTime());
        lessonDTOs.setPersonDTO(teacherToPersonDTOConverter.convert(lesson.getTeacher()));
        lessonDTOs.setClassroomDTO(classroomDTOConverter.convertToClassroomDTO(lesson.getClassroom()));
        lessonDTOs.setGroupsDTO(groupDTOConverter.convertGroups(lesson.getGroups()));
        return lessonDTOs;
    }

    public List<LessonDTO> convertLessons(List<Lesson> lessons) {
        return lessons.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
