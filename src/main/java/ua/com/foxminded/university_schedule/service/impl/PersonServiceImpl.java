package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.PersonDTOConverter;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Person;
import ua.com.foxminded.university_schedule.model.enums.Role;
import ua.com.foxminded.university_schedule.repository.PersonRepository;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

import java.util.List;

@Service
public class PersonServiceImpl implements PersonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PersonServiceImpl.class);
    private static final String PERSON = "Person";

    private final PersonRepository personRepository;
    private final PersonDTOConverter personDTOConverter;

    public PersonServiceImpl(PersonRepository personRepository, PersonDTOConverter personDTOConverter) {
        this.personRepository = personRepository;
        this.personDTOConverter = personDTOConverter;
    }

    @Override
    public PersonDTO findByEmailAsDTO(String email) {
        Person person = personRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException(PERSON, email));
        return personDTOConverter.toPersonDTO(person);
    }

    @Override
    @Transactional
    public void save(PersonDTO personDTO) {
        Person person = personDTOConverter.toPerson(personDTO);
        checkIfExists(person);
        LOGGER.debug("Person saved");
        personRepository.save(person);
    }

    @Transactional
    @Override
    public void update(Person person) {
        findByIdOrThrow(person.getId());
        LOGGER.debug("Person saved");
        personRepository.save(person);
    }

    @Override
    public Person findByEmail(String email) {
        return personRepository.findByEmail(email).orElseThrow(
                () -> new EntityNotFoundException(PERSON, email));
    }

    @Transactional
    @Override
    public void saveAll(List<Person> persons){
        personRepository.saveAll(persons);
    }

    @Transactional
    @Override
    public void update(PersonDTO personDTO) {
        Person person = personRepository.findById(personDTO.getId())
                .orElseThrow(() -> new EntityNotFoundException(PERSON, personDTO.getId()));

        person.setFirstName(personDTO.getFirstName());
        person.setLastName(personDTO.getLastName());
        person.setEmail(personDTO.getEmail());
        person.setRole(Role.valueOf(personDTO.getRole()));
        personRepository.save(person);
        LOGGER.debug("Person updated");
    }

    @Override
    public Page<PersonDTO> findAllAsDTO(Pageable pageable) {
        Page<Person> persons = personRepository.findAll(pageable);
        LOGGER.info("Retrieved persons. Page: {}, Size: {}, Total count: {}", persons.getNumber(), persons.getSize(),
                persons.getTotalElements());
        return persons.map(personDTOConverter::toPersonDTO);
    }

    @Override
    public PersonDTO findByIdAsDTO(int id) {
        Person person = findByIdOrThrow(id);
        LOGGER.info("Retrieved person");
        return personDTOConverter.toPersonDTO(person);
    }

    @Override
    public Person findById(int id) {
        return personRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(PERSON, id));
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        findByIdOrThrow(id);
        personRepository.deleteById(id);
        LOGGER.info("Person was deleted");
    }

    private void checkIfExists(Person person) {
        if (personRepository.findByEmail(person.getEmail()).isPresent()) {
            throw new EntityAlreadyExistsException(PERSON, person.getEmail());
        }
    }

    private Person findByIdOrThrow(int id) {
       return personRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(PERSON, id));
    }

    @Override
    public void checkEditAccess(int id, CustomUserDetails userDetails) {

        boolean ifSelf = userDetails.getPerson().getId().equals(id);
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"));

        if (!ifSelf && !isAdmin) {
            throw new AccessDeniedException("You are not allowed to edit another user's profile.");
        }
    }
}
