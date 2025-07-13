package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.ClassroomDTOConverter;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.dto.form.ClassroomDtoForm;
import ua.com.foxminded.university_schedule.exeption.DuplicateClassroomException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Classroom;
import ua.com.foxminded.university_schedule.repository.ClassroomRepository;
import ua.com.foxminded.university_schedule.service.ClassroomService;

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
    @Transactional
    public void save(ClassroomDTO classroomDTO) {
        Classroom classroom = classroomDTOConverter.toClassroom(classroomDTO);
        checkIfExists(classroom.getName());
        classroomRepository.save(classroom);
        LOGGER.info("Saved classroom {}", classroom.getName());
    }

    @Transactional
    @Override
    public void saveNewClassroom(ClassroomDtoForm classroomDtoForm) {
        checkIfExists(classroomDtoForm.getName());
        Classroom classroom = new Classroom();
        classroom.setName(classroomDtoForm.getName());
        classroom.setFloor(classroomDtoForm.getFloor());
        classroomRepository.save(classroom);
        LOGGER.info("Saved new classroom {}", classroom.getName());
    }

    @Transactional
    @Override
    public void update(ClassroomDtoForm classroomDtoForm) {
        Classroom classroom = findByIdOrThrow(classroomDtoForm.getId());
        classroom.setName(classroomDtoForm.getName());
        classroom.setFloor(classroomDtoForm.getFloor());
        classroomRepository.save(classroom);
        LOGGER.info("Updated classroom {}", classroom.getName());
    }

    @Override
    public Page<ClassroomDTO> findAllAsDTO(Pageable pageable) {
        Page<Classroom> classrooms = classroomRepository.findAll(pageable);
        LOGGER.info("Retrieved classrooms. Page: {}, Size: {}, Total count: {}", classrooms.getNumber(), classrooms.getSize(),
                classrooms.getTotalElements());
        return classrooms.map(classroomDTOConverter::toClassroomDTO);
    }

    @Override
    public ClassroomDTO findByIdAsDTO(int id) {
        Classroom classroom = findByIdOrThrow(id);
        LOGGER.info("Retrieved classroom with ID: {}", id);
        return classroomDTOConverter.toClassroomDTO(classroom);
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        findByIdOrThrow(id);
        classroomRepository.deleteById(id);
        LOGGER.info("Deleted classroom with ID: {}", id);
    }

    private Classroom findByIdOrThrow(int id) {
        return classroomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Classroom", id));
    }

    private Classroom findByNameOrThrow(String name) {
        return classroomRepository.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException("Classroom", name));
    }

    private void checkIfExists(String name) {
       if (classroomRepository.findByName(name).isPresent()) {
           throw new DuplicateClassroomException("Classroom", name);
       }
    }
}
