package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.model.Person;

import java.util.List;
import java.util.Optional;

@Service
public interface PersonService {

    Optional<Person> findByEmail(String email);

    public List<PersonDTO> findAllAsDTO();
}
