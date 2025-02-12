package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TeacherDTOConverter {

    @Autowired
    private ModelMapper modelMapper;

    public TeacherDTO convertToTeacherDTO(Teacher teacher) {
       return modelMapper.map(teacher, TeacherDTO.class);
    }

    public List<TeacherDTO> convertToTeacherToDTO(List<Teacher> teachers) {
        return teachers.stream()
                .map(this::convertToTeacherDTO)
                .collect(Collectors.toList());
    }
}
