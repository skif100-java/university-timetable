package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.TeacherDTOConverter;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.List;
import java.util.Optional;

@Service
public class TeacherServiceImpl implements TeacherService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeacherServiceImpl.class);

    private final TeacherRepository teacherRepository;
    private final TeacherDTOConverter teacherDTOConverter;

    public TeacherServiceImpl(TeacherRepository teacherRepository, TeacherDTOConverter teacherDTOConverter) {
        this.teacherRepository = teacherRepository;
        this.teacherDTOConverter = teacherDTOConverter;
    }

    @Override
    public List<Teacher> findAll() {
        List<Teacher> teachers = teacherRepository.findAll();
        LOGGER.info("Retrieved all teachers. Total count: {}", teachers.size());
        return teachers;
    }

    @Override
    public List<TeacherDTO> findAllAsDTOS() {
        List<Teacher> teachers = teacherRepository.findAll();
        LOGGER.info("Retrieved all teachers. Total count: {}", teachers.size());
        return teacherDTOConverter.convertToTeacherToDTO(teachers);
    }

    @Override
    public Optional<Teacher> findById(int id) {
        findByIdOrThrow(id);
        LOGGER.info("Teacher found: {}", id);
        return teacherRepository.findById(id);
    }

    private void findByIdOrThrow(int id) {
        teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found: ", id));
    }
}
