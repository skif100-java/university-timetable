package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.model.Faculty;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class FacultyDTOConverter {

    private final ModelMapper modelMapper;

    public FacultyDTOConverter(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public FacultyDTO convertToDTO(Faculty faculty) {
        return modelMapper.map(faculty, FacultyDTO.class);
    }

    public List<FacultyDTO> convertListToDTOS(List<Faculty> faculties) {
        return faculties.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
