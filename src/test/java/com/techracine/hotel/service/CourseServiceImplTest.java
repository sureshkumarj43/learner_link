package com.techracine.learnerlink.service;

import com.techracine.learnerlink.dto.CourseRequest;
import com.techracine.learnerlink.exception.DuplicateResourceException;
import com.techracine.learnerlink.exception.ResourceNotFoundException;
import com.techracine.learnerlink.model.Course;
import com.techracine.learnerlink.model.Role;
import com.techracine.learnerlink.model.User;
import com.techracine.learnerlink.repository.CourseRepository;
import com.techracine.learnerlink.repository.UserRepository;
import com.techracine.learnerlink.service.impl.CourseServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Covers CourseServiceImpl, which previously had no dedicated test class
 * even though BookingServiceImpl/EnrollmentServiceImpl-equivalent logic
 * (duplicate checks, instructor-role validation, not-found handling) lives
 * here too. Mirrors the Mockito style already used elsewhere in the suite.
 */
@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CourseServiceImpl courseService;

    private User faculty;
    private CourseRequest request;

    @BeforeEach
    void setUp() {
        faculty = User.builder().id(1L).fullName("Prof. Karthik").username("karthik")
                .email("karthik@example.com").password("hashed").role(Role.FACULTY).enabled(true).build();

        request = new CourseRequest("CS101", "Intro to Programming", "Basics of programming", 3, 1L);
    }

    @Test
    void createCourse_success_savesCourseWithInstructor() {
        when(courseRepository.existsByCourseCode("CS101")).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(faculty));
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> {
            Course c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        Course result = courseService.createCourse(request);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getCourseCode()).isEqualTo("CS101");
        assertThat(result.getInstructor()).isEqualTo(faculty);
    }

    @Test
    void createCourse_duplicateCourseCode_throwsDuplicateResourceException() {
        when(courseRepository.existsByCourseCode("CS101")).thenReturn(true);

        assertThatThrownBy(() -> courseService.createCourse(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Course code already exists");

        verify(courseRepository, never()).save(any());
    }

    @Test
    void createCourse_instructorNotFound_throwsResourceNotFoundException() {
        when(courseRepository.existsByCourseCode("CS101")).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.createCourse(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Instructor");
    }

    @Test
    void createCourse_instructorIsNotFaculty_throwsIllegalArgumentException() {
        User student = User.builder().id(2L).fullName("Divya Shankar").username("divya")
                .email("divya@example.com").password("hashed").role(Role.STUDENT).build();
        request.setInstructorId(2L);

        when(courseRepository.existsByCourseCode("CS101")).thenReturn(false);
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> courseService.createCourse(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not a FACULTY member");

        verify(courseRepository, never()).save(any());
    }

    @Test
    void createCourse_noInstructorProvided_savesWithNullInstructor() {
        request.setInstructorId(null);
        when(courseRepository.existsByCourseCode("CS101")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

        Course result = courseService.createCourse(request);

        assertThat(result.getInstructor()).isNull();
        verifyNoInteractions(userRepository);
    }

    @Test
    void updateCourse_changingToExistingCourseCode_throwsDuplicateResourceException() {
        Course existing = Course.builder().id(5L).courseCode("CS101").title("Intro to Programming")
                .credits(3).instructor(faculty).build();
        CourseRequest updateRequest = new CourseRequest("CS202", "Data Structures", "DS course", 4, 1L);

        when(courseRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(courseRepository.existsByCourseCode("CS202")).thenReturn(true);

        assertThatThrownBy(() -> courseService.updateCourse(5L, updateRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Course code already exists");
    }

    @Test
    void getCourseById_notFound_throwsResourceNotFoundException() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getCourseById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteCourse_success_removesCourse() {
        Course existing = Course.builder().id(5L).courseCode("CS101").title("Intro to Programming").build();
        when(courseRepository.findById(5L)).thenReturn(Optional.of(existing));

        courseService.deleteCourse(5L);

        verify(courseRepository).delete(existing);
    }
}
