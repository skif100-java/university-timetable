package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.model.Person;

import java.util.List;

@Service
public interface PersonService {

    List<Person> findAll();
}
