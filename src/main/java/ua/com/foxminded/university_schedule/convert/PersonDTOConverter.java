package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.model.Person;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PersonDTOConverter {

    private final ModelMapper modelMapper;

    public PersonDTOConverter(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public PersonDTO convert(Person person) {
        return modelMapper.map(person, PersonDTO.class);
    }

    public Person convert(PersonDTO personDTO) {
        return modelMapper.map(personDTO, Person.class);
    }

    public List<PersonDTO> convert(List<Person> persons) {
        return persons.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
