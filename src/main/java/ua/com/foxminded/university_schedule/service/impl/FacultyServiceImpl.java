package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.FacultyDTOConverter;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.dto.form.FacultyDtoForm;
import ua.com.foxminded.university_schedule.dto.form.FacultyGroupForm;
import ua.com.foxminded.university_schedule.exeption.DuplicateGroupInFacultyException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.FacultyExistsException;
import ua.com.foxminded.university_schedule.model.*;
import ua.com.foxminded.university_schedule.repository.FacultyRepository;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
import ua.com.foxminded.university_schedule.service.FacultyService;

@Service
public class FacultyServiceImpl implements FacultyService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FacultyServiceImpl.class);

    private final FacultyRepository facultyRepository;
    private final GroupRepository groupRepository;
    private final FacultyDTOConverter facultyDTOConverter;

    public FacultyServiceImpl(FacultyRepository facultyRepository, GroupRepository groupRepository,
                              FacultyDTOConverter facultyDTOConverter) {
        this.facultyRepository = facultyRepository;
        this.groupRepository = groupRepository;
        this.facultyDTOConverter = facultyDTOConverter;
    }

    @Override
    @Transactional
    public void save(FacultyDTO facultyDTO) {
        Faculty faculty = facultyDTOConverter.toFaculty(facultyDTO);
        checkIfExists(faculty.getName());
        facultyRepository.save(faculty);
        LOGGER.debug("Saved faculty");
    }

    @Transactional
    @Override
    public void saveNewFaculty(FacultyDtoForm facultyDtoForm) {
        checkIfExists(facultyDtoForm.getName());
        Faculty faculty = new Faculty();
        faculty.setName(facultyDtoForm.getName());
        facultyRepository.save(faculty);
        LOGGER.info("Saved new faculty {}", faculty.getName());
    }

    @Transactional
    @Override
    public void update(FacultyDtoForm facultyDtoForm) {
        Faculty faculty = findByIdOrThrow(facultyDtoForm.getId());
        faculty.setName(facultyDtoForm.getName());
        facultyRepository.save(faculty);
        LOGGER.info("Updated faculty {}", faculty.getName());
    }

    @Override
    public Page<FacultyDTO> findAllAsDTO(Pageable pageable) {
        Page<Faculty> faculties = facultyRepository.findAll(pageable);
        LOGGER.info("Retrieved faculties. Page: {}, Size: {}, Total count: {}", faculties.getNumber(), faculties.getSize(),
                faculties.getTotalElements());
        return faculties.map(facultyDTOConverter::toFacultyDTO);
    }

    @Override
    public FacultyDTO findByIdAsDTO(int id) {
        Faculty faculty = findByIdOrThrow(id);
        LOGGER.info("Retrieved faculty with ID: {}", id);
        return facultyDTOConverter.toFacultyDTO(faculty);
    }

    @Transactional
    @Override
    public void addGroup(FacultyGroupForm facultyGroupForm) {
        Faculty faculty = findByIdOrThrow(facultyGroupForm.getFacultyId());
        Group group = findGroupByIdOrThrow(facultyGroupForm.getGroupId());
        if (faculty.getGroups().contains(group)) {
            throw new DuplicateGroupInFacultyException(
                    "Group " + group.getName() +
                            " is already exists into  " + faculty.getName());
        }

        group.setFaculty(faculty);
        groupRepository.save(group);
        LOGGER.info("Group added to faculty.");
    }

    @Transactional
    @Override
    public void removeGroup(FacultyGroupForm facultyGroupForm) {
        Group group = findGroupByIdOrThrow(facultyGroupForm.getGroupId());
        group.setFaculty(null);
        groupRepository.save(group);
        LOGGER.debug("Group removed from faculty.");
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        findByIdOrThrow(id);
        facultyRepository.deleteById(id);
        LOGGER.info("Faculty with ID: {} was deleted", id);
    }

    private Faculty findByIdOrThrow(int id) {
        return facultyRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Faculty", id));
    }

    private Group findGroupByIdOrThrow(int id) {
        return groupRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Group", id));
    }

    private void checkIfExists(String name) {
        if (facultyRepository.findByName(name).isPresent()) {
            throw  new FacultyExistsException("Faculty", name);
        }
    }
}
