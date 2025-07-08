package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.GroupDTOConverter;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.form.GroupStudentForm;
import ua.com.foxminded.university_schedule.exeption.*;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Student;
import ua.com.foxminded.university_schedule.repository.CourseRepository;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
import ua.com.foxminded.university_schedule.repository.StudentRepository;
import ua.com.foxminded.university_schedule.service.GroupService;

import java.util.List;

@Service
public class GroupServiceImpl implements GroupService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GroupServiceImpl.class);

    private final GroupRepository groupRepository;
    private final GroupDTOConverter groupDTOConverter;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public GroupServiceImpl(GroupRepository groupRepository, GroupDTOConverter groupDTOConverter,
                            CourseRepository courseRepository, StudentRepository studentRepository) {
        this.groupRepository = groupRepository;
        this.groupDTOConverter = groupDTOConverter;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional
    public void save(GroupDTO groupDTO) {
        Group group = groupDTOConverter.toGroup(groupDTO);
        checkIfExists(group);
        groupRepository.save(group);
        LOGGER.debug("Group saved");
    }

    @Transactional
    @Override
    public void saveNewGroup(GroupDTO groupDTO) {
        Group group = new Group();
        group.setName(groupDTO.getName());
        checkIfExists(group);
        groupRepository.save(group);
        LOGGER.debug("New group saved");
    }

    @Transactional
    @Override
    public void update(GroupDTO groupDTO) {
        Group group = groupDTOConverter.toGroup(groupDTO);
        checkIfExists(group);
        groupRepository.save(group);
        LOGGER.debug("Updated group {}", groupDTO.getName());
    }

    @Override
    public GroupDTO findByIdAsDTO(int id) {
        Group group = findByIdOrThrow(id);
        LOGGER.info("Retrieved group with ID: {}", id);
        return groupDTOConverter.toGroupDTO(group);
    }

    @Override
    public List<GroupDTO> findAllAsDTO() {
        List<Group> groups = groupRepository.findAll();
        LOGGER.info("Retrieved groups. Total count: {}", groups.size());
        return groupDTOConverter.toGroupsDTO(groups);
    }

    @Override
    public Page<GroupDTO> findAllAsDTO(Pageable pageable) {
        Page<Group> groups = groupRepository.findAll(pageable);
        LOGGER.info("Retrieved groups. Page: {}, Size: {}, Total count: {}", groups.getNumber(), groups.getSize(),
                groups.getTotalElements());
        return groups.map(groupDTOConverter::toGroupDTO);
    }

    @Transactional
    @Override
    public void deleteById(int id) {
        findByIdOrThrow(id);
        groupRepository.deleteById(id);
        LOGGER.info("Deleted group with ID: {}", id);
    }

    @Transactional
    @Override
    public void aadCourseToGroup(int groupId, int courseId) {
        Group group = findByIdOrThrow(groupId);
        Course course = findCourseByIdOrThrow(courseId);
        if (group.getCourses().contains(course)) {
            throw new DuplicateCourseInGroupException("Course " + course.getName() +
                    " is already assigned to group " + group.getName());
        }
        course.getGroups().add(group);
        courseRepository.save(course);
        LOGGER.debug("The course has been added to the group.");
    }

    @Transactional
    @Override
    public void removeCourseFromGroup(int groupId, int courseId) {
        Group group = findByIdOrThrow(groupId);
        Course course = findCourseByIdOrThrow(courseId);
        course.getGroups().remove(group);
        courseRepository.save(course);
        LOGGER.debug("The course has been removed from the group.");
    }

    @Override
    public void addStudentByIdOrEmail(GroupStudentForm form) {
        if (form.getStudentId() != null) {
           addStudentToGroupId(form.getGroupId(), form.getStudentId());
        }else if (form.getStudentEmail() != null) {
           addStudentByEmail(form.getGroupId(), form.getStudentEmail());
        }else {
            throw new IllegalArgumentException("Either studentId or email must be provided");
        }
    }

    @Transactional
    @Override
    public void removeStudentFromGroup(int groupId, int studentId) {
        findByIdOrThrow(groupId);
        Student student = findStudentByIdOrThrow(studentId);
        student.setGroup(null);
        studentRepository.save(student);
        LOGGER.debug("Student removed from the group.");
    }

    private void addStudentByEmail(int groupId, String email) {
        Group group = findByIdOrThrow(groupId);
        Student student = findStudentByEmailOrThrow(email);
        ifStudentHasGroup(group, student);
        student.setGroup(group);
        studentRepository.save(student);
        LOGGER.debug("Student added to the group by email.");
    }

    private void addStudentToGroupId(int groupId, int studentId) {
        Group group = findByIdOrThrow(groupId);
        Student student = findStudentByIdOrThrow(studentId);
        ifStudentHasGroup(group, student);
        student.setGroup(group);
        studentRepository.save(student);
        LOGGER.debug("Student added to the group.");
    }

    private Course findCourseByIdOrThrow(int id) {
       return courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    private Student findStudentByIdOrThrow(int id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student", id));
    }

    private Student findStudentByEmailOrThrow(String email) {
        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new StudentNotFoundException("Student", email));
    }

    private void checkIfExists(Group group) {
        if (groupRepository.findByName(group.getName()).isPresent()) {
            throw new GroupExistsException("Group", group.getName());
        }
    }

    private Group findByIdOrThrow(int id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group", id));
    }

    private void ifStudentHasGroup(Group group, Student student) {
        if (group.getStudents().contains(student) || (student.getGroup() != null)) {
            throw new DuplicateStudentInGroupException("This student already has a group.");
        }
    }
}
