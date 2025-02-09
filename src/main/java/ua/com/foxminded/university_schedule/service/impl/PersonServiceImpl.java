package ua.com.foxminded.university_schedule.service.impl;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.model.Person;
import ua.com.foxminded.university_schedule.repository.PersonRepository;

import java.util.List;

@Service
public class PersonServiceImpl {

    private final PersonRepository personeRepository;

    public PersonServiceImpl(PersonRepository personeRepository) {
        this.personeRepository = personeRepository;
    }

    public List<Person> findAll() {
        return personeRepository.findAll();
    }
}
