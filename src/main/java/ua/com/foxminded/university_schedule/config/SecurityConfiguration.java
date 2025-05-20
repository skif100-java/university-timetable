package ua.com.foxminded.university_schedule.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static ua.com.foxminded.university_schedule.model.enums.Role.*;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfiguration {

    private static final String PATH_LOGIN = "/login";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers(PATH_LOGIN, "/registration").permitAll()
                        .requestMatchers("/admin/**", "/person/getAll/", "/group/**", "/course/**", "/classroom/**").hasAnyAuthority(ADMIN.getAuthority())
                        .requestMatchers("/student/**").hasAnyAuthority(ADMIN.getAuthority(), STUDENT.getAuthority())
                        .requestMatchers("/teacher/**", "/faculty/**").hasAnyAuthority(ADMIN.getAuthority(), TEACHER.getAuthority())
                        .requestMatchers("/lesson/**", "/person/**").hasAnyAuthority(ADMIN.getAuthority(), TEACHER.getAuthority(), STUDENT.getAuthority())
                        .anyRequest().authenticated())
                        .formLogin(login -> login
                                .loginPage(PATH_LOGIN)
                                .usernameParameter("email")
                                .defaultSuccessUrl("/welcome")
                                .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl(PATH_LOGIN)
                        .deleteCookies("JSESSIONID"));
        return http.build();
    }

    @Bean
    @Primary
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
    @Bean
    public PasswordEncoder bcPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
