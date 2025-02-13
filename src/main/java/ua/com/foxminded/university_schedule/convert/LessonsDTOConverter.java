package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.LessonsDTO;
import ua.com.foxminded.university_schedule.model.Lesson;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LessonsDTOConverter {

    private final ModelMapper modelMapper;

    public LessonsDTOConverter(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public LessonsDTO convertToLessonDTO(Lesson lesson) {
        return modelMapper.map(lesson, LessonsDTO.class);
    }

    public List<LessonsDTO> convertLessonsToDTOs(List<Lesson> lessons) {
        return lessons.stream()
                .map(this::convertToLessonDTO)
                .collect(Collectors.toList());
    }
}
