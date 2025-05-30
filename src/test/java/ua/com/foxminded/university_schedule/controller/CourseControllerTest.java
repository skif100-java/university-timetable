package ua.com.foxminded.university_schedule.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.service.CourseService;
import ua.com.foxminded.university_schedule.service.GroupService;
import ua.com.foxminded.university_schedule.service.PersonService;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.Arrays;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser(username = "mood@example.com", roles = {"ADMIN"})
@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @MockitoBean
    private PersonService mockPersonService;

    @MockitoBean
    private CourseService mockCourseService;

    @MockitoBean
    private TeacherService teacherService;

    @MockitoBean
    private GroupService groupService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAll_ShouldReturnCoursesView_WhenPageIsRequest() throws Exception {

        CourseDTO courseDTO1 = CourseDTO.builder()
                .name("Computer Science")
                .description("The study of algorithms, computing systems, and data processing")
                .build();

        CourseDTO courseDTO2 = CourseDTO.builder()
                .name("Physics")
                .description("Basic principles of mechanics and thermodynamics")
                .build();

        Pageable pageable = PageRequest.of(0, 10);

        when(mockCourseService.findAllAsDTO(pageable)).thenReturn(new PageImpl<>(Arrays.asList(courseDTO1, courseDTO2)));

        mockMvc.perform(get("/course")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("course"))
                .andExpect(model().attributeExists("courses", "totalPages", "sizePage", "currentPage"))
                .andExpect(model().attribute("courses", hasSize(2)));
    }

    @Test
    void getProfile_ShouldReturnDetailsView_WhenIsIsGiven() throws Exception{
        int courseId = 2;

        CourseDTO courseDTO = CourseDTO.builder()
                .id(2)
                .name("Computer Science")
                .description("The study of algorithms, computing systems, and data processing")
                .build();

        when(mockCourseService.findByIdAsDTO(courseId)).thenReturn(courseDTO);

        mockMvc.perform(get("/course/profile")
                .param("id", String.valueOf(courseId)))
                .andExpect(status().isOk())
                .andExpect(view().name("course-details"))
                .andExpect(model().attributeExists("courseDetails", "teachersDTO", "groupsDTO"))
                .andExpect(model().attribute("courseDetails", courseDTO));
    }
}