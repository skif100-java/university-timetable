package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.ClassroomDTOConverter;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Classroom;
import ua.com.foxminded.university_schedule.repository.ClassroomRepository;
import ua.com.foxminded.university_schedule.service.ClassroomService;

import java.util.List;
import java.util.Optional;

@Service
public class ClassroomServiceImpl implements ClassroomService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ClassroomServiceImpl.class);


    private final ClassroomRepository classroomRepository;
    private final ClassroomDTOConverter classroomDTOConverter;

    public ClassroomServiceImpl(ClassroomRepository classroomRepository, ClassroomDTOConverter classroomDTOConverter) {
        this.classroomRepository = classroomRepository;
        this.classroomDTOConverter = classroomDTOConverter;
    }

    @Override
    public List<Classroom> findAll() {
        List<Classroom> classrooms = classroomRepository.findAll();
        LOGGER.info("Retrieved all classrooms. Total count: {}", classrooms.size());
        return classroomRepository.findAll();
    }

    @Override
    @Transactional
    public void save(Classroom classroom) {
        LOGGER.debug("Saved {}", classroom.getRoomNumber());
        classroomRepository.save(classroom);
    }

    @Override
    public List<ClassroomDTO> findAllAsDTO() {
        List<Classroom> classrooms = classroomRepository.findAll();
        LOGGER.info("Retrieved all classrooms. Total count: {}", classrooms.size());
        return classroomDTOConverter.convertToClassroomDTO(classrooms);
    }

    @Override
    public Optional<Classroom> findByIdAsDTO(int id) {
        LOGGER.info("Retrieved  ID: {}", id);
        return classroomRepository.findById(id);
    }

    @Override
    @Transactional
    public void delete(int id) {
        findByIdOrThrow(id);
        classroomRepository.deleteById(id);
        LOGGER.info("Deleted ID: {}", id);
    }

    private void findByIdOrThrow(int id) {
        classroomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Classroom not found: ", id));
    }
}
