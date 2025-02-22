package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.LessonsDTO;
import ua.com.foxminded.university_schedule.model.Lesson;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LessonsDTOConverter {

    private final ModelMapper modelMapper;
    private final TeacherToPersonDTOConverter teacherToPersonDTOConverter;

    public LessonsDTOConverter(ModelMapper modelMapper, TeacherToPersonDTOConverter teacherToPersonDTOConverter) {
        this.modelMapper = modelMapper;
        this.teacherToPersonDTOConverter = teacherToPersonDTOConverter;
    }

    public LessonsDTO convertToLessonDTO(Lesson lesson) {
        return modelMapper.map(lesson, LessonsDTO.class);
    }

    public List<LessonsDTO> convertLessonsToDTOs(List<Lesson> lessons) {
        return lessons.stream()
                .map(this::convertToLessonDTO)
                .collect(Collectors.toList());
    }

    public LessonsDTO convertToLessonDTOWithTeacher(Lesson lesson) {
        LessonsDTO lessonsDTOs = new LessonsDTO();
        lessonsDTOs.setTypeLesson(lesson.getType().name());
        lessonsDTOs.setStartTime(lesson.getStartTime());
        lessonsDTOs.setEndTime(lesson.getEndTime());
        lessonsDTOs.setPersonDTO(teacherToPersonDTOConverter.convert(lesson.getTeacher()));
        lessonsDTOs.setClassroom(lesson.getClassroom());
        return lessonsDTOs;
    }

    public List<LessonsDTO> convertLessonsDTOWithTeacher(List<Lesson> lessons) {
        return lessons.stream()
                .map(this::convertToLessonDTOWithTeacher)
                .collect(Collectors.toList());
    }
}
