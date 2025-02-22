package ua.com.foxminded.university_schedule.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TeacherToPersonDTOConverter implements Converter<Teacher, PersonDTO> {

    @Override
    public PersonDTO convert(Teacher teacher) {
        PersonDTO personDTO = new PersonDTO();
        personDTO.setFirstName(teacher.getFirstName());
        personDTO.setLastName(teacher.getLastName());
        personDTO.setEmail(teacher.getEmail());
        return personDTO;
    }

    public List<PersonDTO> convertTeachers(List<Teacher> teachers) {
        return teachers.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
