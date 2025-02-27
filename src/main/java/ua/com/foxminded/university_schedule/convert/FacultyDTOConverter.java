package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.model.Faculty;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class FacultyDTOConverter implements Converter<Faculty, FacultyDTO> {

    private final GroupDTOConverter groupDTOConverter;
    private final ModelMapper modelMapper;

    public FacultyDTOConverter(GroupDTOConverter groupDTOConverter, ModelMapper modelMapper) {
        this.groupDTOConverter = groupDTOConverter;
        this.modelMapper = modelMapper;
    }

    public Faculty convert(FacultyDTO facultyDTO) {
        return modelMapper.map(facultyDTO, Faculty.class);
    }

    @Override
    public FacultyDTO convert(Faculty faculty) {
        FacultyDTO facultyDTO = new FacultyDTO();
        facultyDTO.setName(faculty.getName());
        facultyDTO.setGroupsDTO(groupDTOConverter.convertGroups(faculty.getGroups()));
        return facultyDTO;
    }

    public List<FacultyDTO> convertFaculties(List<Faculty> faculties) {
        return faculties.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
