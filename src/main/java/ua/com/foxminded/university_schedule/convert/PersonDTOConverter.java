package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.model.Person;

@Mapper(componentModel = "spring")
public interface PersonDTOConverter {

    PersonDTO toPersonDTO(Person person);

    Person toPerson(PersonDTO personDTO);
}
