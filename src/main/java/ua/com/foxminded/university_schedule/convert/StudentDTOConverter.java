package ua.com.foxminded.university_schedule.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.model.Student;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class StudentDTOConverter implements Converter<Student, StudentDTO> {

    private final GroupDTOConverter groupDTOConverter;

    public StudentDTOConverter(GroupDTOConverter groupDTOConverter) {
        this.groupDTOConverter = groupDTOConverter;
    }

    @Override
    public StudentDTO convert(Student student) {
        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setFirstName(student.getFirstName());
        studentDTO.setLastName(student.getLastName());
        studentDTO.setEmail(student.getEmail());
        studentDTO.setGroupDTO(groupDTOConverter.convert(student.getGroup()));
        return studentDTO;
    }

    public List<StudentDTO> convertStudents(List<Student> students) {
        return students.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
