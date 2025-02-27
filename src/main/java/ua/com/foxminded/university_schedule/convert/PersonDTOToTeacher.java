package ua.com.foxminded.university_schedule.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.model.Teacher;

@Component
public class PersonDTOToTeacher implements Converter<PersonDTO, Teacher> {

    @Override
    public Teacher convert(PersonDTO personDTO) {
        Teacher teacher = new Teacher();
        teacher.setFirstName(personDTO.getFirstName());
        teacher.setLastName(personDTO.getLastName());
        teacher.setEmail(personDTO.getEmail());
        return teacher;
    }
}
