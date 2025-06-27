package ua.com.foxminded.university_schedule.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GroupServiceImplTest {

    @Mock
    private GroupRepository mockGroupRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GroupDTOConverter mockGroupDTOConverter;

    @InjectMocks
    private GroupServiceImpl groupServiceImpl;

    private Group group;
    private GroupDTO groupDTO;
    private final int groupId = 21;
    private final String groupName = "ML-09";

    @BeforeEach
    void setUp() {
        group = new Group();
        group.setId(groupId);
        group.setName(groupName);

        groupDTO = new GroupDTO();
        groupDTO.setName(groupName);
    }

    @Test
    void save_ShouldSavedGroup_WhenGroupDoesNotExistsIntoDatabase() {
        when(mockGroupDTOConverter.toGroup(groupDTO)).thenReturn(group);
        when(mockGroupRepository.findByName(groupName)).thenReturn(Optional.empty());

        groupServiceImpl.save(groupDTO);

        verify(mockGroupDTOConverter).toGroup(groupDTO);
        verify(mockGroupRepository).findByName(groupName);
        verify(mockGroupRepository).save(group);
    }

    @Test
    void saveNewGroup_ShouldSavedNewGroup_WhenGroupDoesNotExistsIntoDatabase() {
        String expectedNameGroup = "ML-09";

        when(mockGroupRepository.findByName(groupName)).thenReturn(Optional.empty());
        groupServiceImpl.saveNewGroup(groupDTO);

        ArgumentCaptor<Group> captorGroup = ArgumentCaptor.forClass(Group.class);
        verify(mockGroupRepository).save(captorGroup.capture());
        Group savedGroup = captorGroup.getValue();

        assertEquals(expectedNameGroup, savedGroup.getName());
        assertTrue(savedGroup.getCourses().isEmpty());
        assertTrue(savedGroup.getStudents().isEmpty());
    }

    @Test
    void save_ShouldThrowEntityAlreadyExistsException_WhenGroupExistsIntoDatabase() {
        when(mockGroupDTOConverter.toGroup(groupDTO)).thenReturn(group);
        when(mockGroupRepository.findByName(groupName)).thenReturn(Optional.of(group));

        GroupExistsException exception = assertThrows(GroupExistsException.class,
                () -> groupServiceImpl.save(groupDTO));

        assertEquals("Group with " + groupName + " already exists.", exception.getMessage());

        verify(mockGroupRepository).findByName(groupName);
        verify(mockGroupRepository, never()).save(group);
    }

    @Test
    void findByIdAsDTO_ShouldReturnGroupDTO_WhenGroupExists() {
        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(mockGroupDTOConverter.toGroupDTO(group)).thenReturn(groupDTO);

        GroupDTO result = groupServiceImpl.findByIdAsDTO(groupId);

        assertNotNull(result);
        assertEquals(group.getName(), result.getName());

        verify(mockGroupRepository).findById(groupId);
        verify(mockGroupDTOConverter).toGroupDTO(group);
    }

    @Test
    void findByIdAsDTO_ShouldThrowEntityNotFoundException_WhenGroupDoesNotExists() {
        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> groupServiceImpl.findByIdAsDTO(groupId));

        assertEquals("Group with ID " + groupId + " not found.", exception.getMessage());

        verify(mockGroupRepository).findById(groupId);
        verify(mockGroupDTOConverter, never()).toGroupDTO(group);
    }

    @Test
    void findAllAsDTO_ShouldReturnPageOfGroup_WhenGroupExists() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Group> groups = List.of(group);
        Page<Group> expectedPage = new PageImpl<>(groups, pageable, groups.size());

        when(mockGroupRepository.findAll(pageable)).thenReturn(expectedPage);
        when(mockGroupDTOConverter.toGroupDTO(group)).thenReturn(groupDTO);

        Page<GroupDTO> recivedPage = groupServiceImpl.findAllAsDTO(pageable);

        assertNotNull(recivedPage);
        assertEquals(expectedPage.getContent().get(0).getName(), recivedPage.getContent().get(0).getName());
        assertEquals(expectedPage.getTotalPages(), recivedPage.getTotalElements());
    }

    @Test
    void deleteById_ShouldDeletedGroup_WhenGroupExists() {
        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));

        groupServiceImpl.deleteById(groupId);

        verify(mockGroupRepository).findById(groupId);
        verify(mockGroupRepository).deleteById(groupId);
    }

    @Test
    void deleteById_ShouldThrowEntityNotFoundException_WhenGroupDoesNotExists() {
        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> groupServiceImpl.deleteById(groupId));

        assertEquals("Group with ID " + groupId + " not found.", exception.getMessage());
        verify(mockGroupRepository).findById(groupId);
        verify(mockGroupRepository, never()).deleteById(groupId);
    }

    @Test
    void update_ShouldUpdatedGroup_WhenGroupIsExists() {
        when(mockGroupDTOConverter.toGroup(groupDTO)).thenReturn(group);
        groupServiceImpl.update(groupDTO);
        verify(mockGroupDTOConverter).toGroup(groupDTO);
        verify(mockGroupRepository).save(group);
    }

    @Test
    void addCourseToGroup_ShouldAddedCourseToGroup_WhenCourseNotAssignedToGroup() {
        Course course = new Course();
        course.setId(5);
        course.setName("Computer Science");
        course.setDescription("The study of algorithms, computing systems, and data processing");

        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(courseRepository.findById(course.getId())).thenReturn(Optional.of(course));

        groupServiceImpl.aadCourseToGroup(groupId, course.getId());
        assertTrue(course.getGroups().contains(group));
        verify(courseRepository).save(course);
    }

    @Test
    void addCourseToGroup_ShouldThrowException_WhenCourseIsAssignedToGroup() {
        Course course = new Course();
        course.setId(5);
        course.setName("Computer Science");
        course.setDescription("The study of algorithms, computing systems, and data processing");
        group.getCourses().add(course);

        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(courseRepository.findById(course.getId())).thenReturn(Optional.of(course));
        DuplicateCourseInGroupException exception = assertThrows(DuplicateCourseInGroupException.class,
                () -> groupServiceImpl.aadCourseToGroup(groupId, course.getId()));

        assertEquals("Course Computer Science is already assigned to group ML-09", exception.getMessage());
        verify(mockGroupRepository, never()).save(group);
    }

    @Test
    void removeCourseFromGroup_ShouldRemovedCourseFromGroup_WhenCourseIsAssignedToGroup() {
        Course course = new Course();
        course.setId(5);
        course.setName("Computer Science");
        course.setDescription("The study of algorithms, computing systems, and data processing");

        group.setCourses(new ArrayList<>(List.of(course)));

        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(courseRepository.findById(course.getId())).thenReturn(Optional.of(course));

        groupServiceImpl.removeCourseFromGroup(groupId, course.getId());

        assertFalse(course.getGroups().contains(course));
        verify(courseRepository).save(course);
    }

    @Test
    void addStudentToGroupByIdOrEmail_ShouldAddedStudentToGroup_WhenStudentByIdOrEmailNotAssignedToGroupId() {
        Student student = new Student();
        student.setId(45);
        student.setFirstName("Karl");
        student.setLastName("Nigan");
        student.setEmail("karlnigan@mail.com");

        GroupStudentForm groupStudentForm = new GroupStudentForm();
        groupStudentForm.setGroupId(groupId);
        groupStudentForm.setStudentId(student.getId());

        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));

        groupServiceImpl.addStudentByIdOrEmail(groupStudentForm);
        assertEquals(student.getGroup().getId(), group.getId());
        assertEquals(student.getGroup().getName(), group.getName());
        assertEquals(student.getGroup().getFaculty(), group.getFaculty());
        assertEquals(student.getGroup().getLessons(), group.getLessons());
        assertEquals(student.getGroup().getCourses(), group.getCourses());
        verify(studentRepository).save(student);
    }

    @Test
    void addStudentToGroupByIdOrEmail_ShouldThrowException_WhenStudentByIdOrEmailNotFoundId() {
        int studentId = 435;

        GroupStudentForm groupStudentForm = new GroupStudentForm();
        groupStudentForm.setGroupId(groupId);
        groupStudentForm.setStudentId(studentId);

       when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
       when(studentRepository.findById(studentId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> groupServiceImpl.addStudentByIdOrEmail(groupStudentForm));

        assertEquals("Student with ID 435 not found.", exception.getMessage());

        verify(mockGroupRepository, never()).save(group);
    }

    @Test
    void removeStudentFromGroup_ShouldRemovedStudentFroGroup_WhenStudentIsAssignedToGroup() {
        Student student = new Student();
        student.setId(45);
        student.setFirstName("Karl");
        student.setLastName("Nigan");
        student.setEmail("karlnigan@mail.com");

        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));

        groupServiceImpl.removeStudentFromGroup(groupId, student.getId());

        assertNull(student.getGroup());
        verify(studentRepository).save(student);
    }

    @Test
    void removeStudentFromGroup_ShouldThrowException_WhenGroupNotFound() {
        int idGroup =456;
        int studentId = 435;
        when(mockGroupRepository.findById(idGroup)).thenReturn(Optional.empty());
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> groupServiceImpl.removeStudentFromGroup(idGroup, studentId));

        assertEquals("Group with ID 456 not found.", exception.getMessage());
        verify(mockGroupRepository, never()).save(group);
    }

    @Test
    void addStudentToGroupByIdOrEmail_ShouldAddedStudentToGroup_WhenStudentByIdOrEmailNotAssignedToGroup() {
        Student student = new Student();
        student.setId(45);
        student.setFirstName("Karl");
        student.setLastName("Nigan");
        student.setEmail("karlnigan@mail.com");

        GroupStudentForm groupStudentForm = new GroupStudentForm();
        groupStudentForm.setGroupId(groupId);
        groupStudentForm.setStudentEmail(student.getEmail());

        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(studentRepository.findByEmail(student.getEmail())).thenReturn(Optional.of(student));

        groupServiceImpl.addStudentByIdOrEmail(groupStudentForm);
        assertEquals(student.getGroup().getId(), group.getId());
        assertEquals(student.getGroup().getName(), group.getName());
        assertEquals(student.getGroup().getFaculty(), group.getFaculty());
        assertEquals(student.getGroup().getLessons(), group.getLessons());
        assertEquals(student.getGroup().getCourses(), group.getCourses());
        verify(studentRepository).save(student);
    }
}