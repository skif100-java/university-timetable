package ua.com.foxminded.university_schedule.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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
                        .requestMatchers(PATH_LOGIN, "/person/create", "/welcome").permitAll()

                        .requestMatchers(
                                "/person/getAll/**",
                                "/person/create/**",
                                "person/find",
                                "/group/profile/delete/**",
                                "/admin/**",
                                "/classroom/**",
                                "/student/create/**",
                                "/teacher/create/**",
                                "/person/profile/delete/**",
                                "/student/profile/delete/**",
                                "/teacher/profile/delete/**",
                                "/faculty/**"
                        ).hasAuthority(ADMIN.getAuthority())

                        .requestMatchers(
                                "/course/create/**",
                                "/course/profile/delete",
                                "/course/profile/delete/**",
                                "/course/profile/edit/**",
                                "/course/profile/remove-teacher/**",
                                "/course/profile/add-teacher/**",
                                "/course/profile/remove-group/**",
                                "/course/profile/add-group/**",
                                "/group/profile/edit",
                                "/group/create",
                                "/group/profile/add-course/**",
                                "/group/profile/remove-course/**",
                                "/group/profile/add-student/**",
                                "/group/profile/remove-student/**",
                                "/student/profile/change-group/**",
                                "lesson/create/**",
                                "lesson/profile/delete/**",
                                "lesson/profile/edit/**"
                                ).hasAnyAuthority(ADMIN.getAuthority(), STUFF.getAuthority())

                        .requestMatchers(
                                "/teacher",
                                "/teacher/profile/**"
                        ).hasAnyAuthority(ADMIN.getAuthority(), TEACHER.getAuthority())

                        .requestMatchers(
                                "/person/**",
                                "/course/getAll",
                                "/course/profile",
                                "/group/getAll",
                                "/group/profile",
                                "/student",
                                "/student/profile/view-students/",
                                "/student/profile/**",
                                "/lesson",
                                "/lesson/profile/**"
                        ).hasAnyAuthority(ADMIN.getAuthority(), TEACHER.getAuthority(), STUDENT.getAuthority(), STUFF.getAuthority())

                        .requestMatchers(
                                "/student/day-schedule/**",
                                "/student/week-schedule/**",
                                "/student/schedule/**"
                                ).hasAnyAuthority(STUDENT.getAuthority())

                        .requestMatchers(
                                "/teacher/day-schedule/**",
                                "/teacher/schedule/**"
                        ).hasAnyAuthority(TEACHER.getAuthority())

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
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
