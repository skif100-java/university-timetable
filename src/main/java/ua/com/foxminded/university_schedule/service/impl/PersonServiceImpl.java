package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.PersonDTOConverter;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.model.Person;
import ua.com.foxminded.university_schedule.repository.PersonRepository;
import ua.com.foxminded.university_schedule.service.PersonService;

import java.util.List;
import java.util.Optional;

@Service
public class PersonServiceImpl implements PersonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PersonServiceImpl.class);

    private final PersonRepository personRepository;
    private final PersonDTOConverter personDTOConverter;

    public PersonServiceImpl(PersonRepository personRepository, PersonDTOConverter personDTOConverter) {
        this.personRepository = personRepository;
        this.personDTOConverter = personDTOConverter;
    }

    @Override
    public Optional<Person> findByEmail(String email) {
        return personRepository.findByEmail(email);
    }

    @Override
    public Page<PersonDTO> findAllAsDTO(Pageable pageable) {
        Page<Person> persons = personRepository.findAll(pageable);
        LOGGER.info("Retrieved persons. Page: {}, Size: {}, Total count: {}", persons.getNumber(), persons.getSize(),
                persons.getTotalElements());
        return persons.map(personDTOConverter::convert);
    }
}
