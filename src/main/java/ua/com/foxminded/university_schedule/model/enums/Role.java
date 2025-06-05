package ua.com.foxminded.university_schedule.model.enums;

import org.springframework.security.core.GrantedAuthority;

public enum Role implements GrantedAuthority {
	TEACHER, STUDENT, ADMIN, STUFF;

	@Override
	public String getAuthority() {
		return name();
	}
}
