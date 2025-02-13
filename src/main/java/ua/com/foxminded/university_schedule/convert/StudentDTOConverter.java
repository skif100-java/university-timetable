package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.model.Student;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class StudentDTOConverter {


    private final ModelMapper modelMapper;

    public StudentDTOConverter(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public StudentDTO convertToDTO(Student student) {
        return modelMapper.map(student, StudentDTO.class);
    }

    public List<StudentDTO> convertListToDTOS(List<Student> students) {
        return students.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
