package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.PersonDTOConverter;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.dto.UserRegisterDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.PasswordChangeException;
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
    private final PasswordEncoder encoder;

    public PersonServiceImpl(PersonRepository personRepository, PersonDTOConverter personDTOConverter, PasswordEncoder encoder) {
        this.personRepository = personRepository;
        this.personDTOConverter = personDTOConverter;
        this.encoder = encoder;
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
        checkIfExists(person.getEmail());
        LOGGER.debug("Person saved");
        personRepository.save(person);
    }

    @Transactional
    @Override
    public void save(UserRegisterDTO userRegisterDTO) {
        checkIfExists(userRegisterDTO.getEmail());
        ifPasswordMatches(userRegisterDTO.getPassword(), userRegisterDTO.getConfirmPassword());

        Person person = new Person();
        person.setFirstName(userRegisterDTO.getFirstName());
        person.setLastName(userRegisterDTO.getLastName());
        person.setEmail(userRegisterDTO.getEmail());
        person.setRole(Role.valueOf(userRegisterDTO.getRole()));
        person.setPassword(encoder.encode(userRegisterDTO.getPassword()));
        LOGGER.debug("New user was saved");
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
        LOGGER.debug("All Persons saved");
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

    @Override
    public void checkEditAccess(int id, CustomUserDetails userDetails) {

        boolean ifSelf = userDetails.getPerson().getId().equals(id);
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"));

        if (!ifSelf && !isAdmin) {
            throw new AccessDeniedException("You are not allowed to edit another user's profile.");
        }
    }

    @Override
    public void changePassword(int id, String oldPassword,
                               String newPassword,
                               String confirmPassword) {
        Person person = findById(id);

        if (!encoder.matches(oldPassword, person.getPassword())) {
            throw new PasswordChangeException("Incorrect old password.");
        }

        if (encoder.matches(newPassword, person.getPassword())) {
            throw new PasswordChangeException("The new password must be different.");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new PasswordChangeException("Passwords do not match.");
        }
        person.setPassword(encoder.encode(newPassword));
        update(person);
        LOGGER.debug("User password was been updated");
    }

    private void checkIfExists(String email) {
        if (personRepository.findByEmail(email).isPresent()) {
            throw new EntityAlreadyExistsException(PERSON, email);
        }
    }

    private Person findByIdOrThrow(int id) {
       return personRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(PERSON, id));
    }

    private void ifPasswordMatches(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new PasswordChangeException("Passwords do not match.");
        }
    }
}
