package ua.com.foxminded.university_schedule.service.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import ua.com.foxminded.university_schedule.model.Person;

import java.io.Serial;
import java.util.Collection;

public class CustomUserDetails implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Person person;

    public CustomUserDetails(Person person) {
        this.person = person;
    }

    public Person getPerson() {
        return person;
    }

    public int getId() {
        return person.getId();
    }

    public String getFirstName() {
        return person.getFirstName();
    }

    public String getLastName() {
        return person.getLastName();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return java.util.Collections.singleton(person.getRole());
    }

    @Override
    public String getPassword() {
        return person.getPassword();
    }

    @Override
    public String getUsername() {
        return person.getEmail();
    }
}
