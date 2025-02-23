package ua.com.foxminded.university_schedule.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.model.Student;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class StudentToPersonDTOConverter implements Converter<Student, PersonDTO> {

    @Override
    public PersonDTO convert(Student student) {
        PersonDTO personDTO = new PersonDTO();
        personDTO.setFirstName(student.getFirstName());
        personDTO.setLastName(student.getLastName());
        personDTO.setEmail(student.getEmail());
        return personDTO;
    }

    public List<PersonDTO> convertStudents(List<Student> students) {
        return students.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
