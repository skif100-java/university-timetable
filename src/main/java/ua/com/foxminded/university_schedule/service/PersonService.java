package ua.com.foxminded.university_schedule.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.dto.UserRegisterDTO;
import ua.com.foxminded.university_schedule.model.Person;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

import java.util.List;

@Service
public interface PersonService {

    PersonDTO findByEmailAsDTO(String email);

    void save(PersonDTO personDTO);

    @Transactional
    void save(UserRegisterDTO userRegisterDTO);

    @Transactional
    void update(Person person);

    Person findByEmail(String email);

    @Transactional
    void saveAll(List<Person> persons);

    void update(PersonDTO personDTO);

    Page<PersonDTO> findAllAsDTO(Pageable pageable);

    PersonDTO findByIdAsDTO(int id);

    Person findById(int id);

    void deleteById(int id);

    void checkEditAccess(int id, CustomUserDetails userDetails);

    void changePassword(int id, String oldPassword,
                        String newPassword,
                        String confirmPassword);

}
