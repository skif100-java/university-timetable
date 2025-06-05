package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.model.Person;

@Mapper(componentModel = "spring")
public interface PersonDTOConverter {

    @Mapping(source = "role", target = "role")
    PersonDTO toPersonDTO(Person person);

    @Mapping(source = "role", target = "role")
    Person toPerson(PersonDTO personDTO);
}
