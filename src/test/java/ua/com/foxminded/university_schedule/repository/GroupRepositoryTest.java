package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Group;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class GroupRepositoryTest {

    @Autowired
    private GroupRepository groupRepository;

    @Test
    void findByName_ShouldReturnGroup_WhenGroupExists() {

        Group expectedGroup = new Group(3, "PH-06");
        Optional<Group> foundGroup = groupRepository.findByName(expectedGroup.getName());

        assertTrue(foundGroup.isPresent());
        assertEquals(expectedGroup.getId(), foundGroup.get().getId());
        assertEquals(expectedGroup.getName(), foundGroup.get().getName());
    }

    @Test
    void findByName_ShouldReturnEmptyGroup_WhenGroupNotExists() {

        Group expectedGroup = new Group(45, "XQ-00");
        Optional<Group> foundGroup = groupRepository.findByName(expectedGroup.getName());

        assertTrue(foundGroup.isEmpty());
    }
}