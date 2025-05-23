//package ua.com.foxminded.university_schedule.config;
//
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import ua.com.foxminded.university_schedule.model.Person;
//import ua.com.foxminded.university_schedule.repository.PersonRepository;
//
//import java.util.List;
//
//@Service
//public class PasswordHashMigrationService {
//
//    private final PersonRepository personRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    public PasswordHashMigrationService(PersonRepository personRepository) {
//        this.personRepository = personRepository;
//        this.passwordEncoder = new BCryptPasswordEncoder();
//    }
//
//    @Transactional
//    public void hashPlainTextPasswords() {
//        List<Person> users = personRepository.findAll();
//
//        for (Person user : users) {
//            String password = user.getPassword();
//
//            if (password != null && !password.startsWith("$2a$")) {
//                String hashed = passwordEncoder.encode(password);
//                user.setPassword(hashed);
//            }
//        }
//
//        personRepository.saveAll(users);
//    }
//}
