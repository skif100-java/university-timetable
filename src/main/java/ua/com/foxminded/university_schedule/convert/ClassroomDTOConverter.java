package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.model.Classroom;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ClassroomDTOConverter {

    public ClassroomDTOConverter(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    private final ModelMapper modelMapper;

    public ClassroomDTO convertToClassroomDTO(Classroom classroom) {
        return modelMapper.map(classroom, ClassroomDTO.class);
    }

    public Classroom convertToClassroom(ClassroomDTO classroomDTO) {
        return modelMapper.map(classroomDTO, Classroom.class);
    }

    public List<ClassroomDTO> convertToClassroomDTO(List<Classroom> classrooms) {
        return classrooms.stream()
                .map(this::convertToClassroomDTO)
                .collect(Collectors.toList());
    }
}
