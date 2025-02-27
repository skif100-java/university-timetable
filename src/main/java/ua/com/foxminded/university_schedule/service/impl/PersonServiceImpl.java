package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.PersonDTOConverter;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Person;
import ua.com.foxminded.university_schedule.repository.PersonRepository;
import ua.com.foxminded.university_schedule.service.PersonService;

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
    public PersonDTO findByEmailAsDTO(String email) {
        Person person = personRepository.findByEmail(email)
                .orElseThrow(() -> new EntityAlreadyExistsException("Person", email));
        return personDTOConverter.convert(person);
    }

    @Override
    public void save(PersonDTO personDTO) {
        checkIfExists(personDTO);
        LOGGER.debug("Person saved");
        personRepository.save(personDTOConverter.convert(personDTO));
    }

    @Override
    public Page<PersonDTO> findAllAsDTO(Pageable pageable) {
        Page<Person> persons = personRepository.findAll(pageable);
        LOGGER.info("Retrieved persons. Page: {}, Size: {}, Total count: {}", persons.getNumber(), persons.getSize(),
                persons.getTotalElements());
        return persons.map(personDTOConverter::convert);
    }

    @Override
    public Optional<PersonDTO> findByIdAsDTO(int id) {
        findByIdOrThrow(id);
        Optional<Person> person = personRepository.findById(id);
        LOGGER.info("Retrieved person");
        return person.map(personDTOConverter::convert);
    }

    @Override
    public void deleteById(int id) {
        findByIdOrThrow(id);
        personRepository.deleteById(id);
        LOGGER.info("Person was deleted");
    }

    private void checkIfExists(Person person) {
        if (personRepository.findByEmail(person.getEmail()).isPresent()) {
            throw new EntityAlreadyExistsException("Person", person.getEmail());
        }
    }

    private void checkIfExists(PersonDTO personDTO) {
        if (personRepository.findByEmail(personDTO.getEmail()).isPresent()) {
            throw new EntityAlreadyExistsException("Person", personDTO.getEmail());
        }
    }


    private void findByIdOrThrow(int id) {
        personRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Person", id));
    }
}
