package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TeacherDTOConverter implements Converter<Teacher, TeacherDTO> {

    private final CourseDTOConverter courseDTOConverter;
    private final LessonsDTOConverter lessonsDTOConverter;
    private final ModelMapper modelMapper;

    public TeacherDTOConverter(CourseDTOConverter courseDTOConverter, LessonsDTOConverter lessonsDTOConverter, ModelMapper modelMapper) {
        this.courseDTOConverter = courseDTOConverter;
        this.lessonsDTOConverter = lessonsDTOConverter;
        this.modelMapper = modelMapper;
    }

    public Teacher convert(TeacherDTO teacherDTO) {
        return modelMapper.map(teacherDTO, Teacher.class);
    }

    @Override
    public TeacherDTO convert(Teacher teacher) {
        TeacherDTO teacherDTO = new TeacherDTO();
        teacherDTO.setFirstName(teacher.getFirstName());
        teacherDTO.setLastName(teacher.getLastName());
        teacherDTO.setEmail(teacher.getEmail());
        teacherDTO.setDegree(teacher.getDegree());
        teacherDTO.setCoursesDTO(courseDTOConverter.convertCourses(teacher.getCourses()));
        teacherDTO.setLessonsDTO(lessonsDTOConverter.convertLessons(teacher.getLessons()));
       return teacherDTO;
    }

    public List<TeacherDTO> convertTeachers(List<Teacher> teachers) {
        return teachers.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
