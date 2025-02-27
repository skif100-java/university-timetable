package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.PersonDTO;

import java.util.Optional;

@Service
public interface PersonService {

    PersonDTO findByEmailAsDTO(String email);

    void save(PersonDTO personDTO);

    Page<PersonDTO> findAllAsDTO(Pageable pageable);

    Optional<PersonDTO> findByIdAsDTO(int id);

    void deleteById(int id);
}
