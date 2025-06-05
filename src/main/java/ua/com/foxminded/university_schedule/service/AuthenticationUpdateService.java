package ua.com.foxminded.university_schedule.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.service.security.CustomUserDetails;

@Service
public class AuthenticationUpdateService {

    public void updateAuthentication(CustomUserDetails userDetails, PersonDTO personDTO, HttpServletRequest request) {

        userDetails.getPerson().setFirstName(personDTO.getFirstName());
        userDetails.getPerson().setLastName(personDTO.getLastName());
        userDetails.getPerson().setEmail(personDTO.getEmail());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Authentication newAuth = new UsernamePasswordAuthenticationToken(
                userDetails,
                auth.getCredentials(),
                auth.getAuthorities()
        );

        SecurityContextHolder.getContext().setAuthentication(newAuth);

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext()
            );
        }
    }
}
