package com.example.Patashala;

import com.example.Patashala.model.Course;
import com.example.Patashala.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class CourseRepositoryTest {

    @Autowired
    private CourseRepository courseRepository;

    @Test
    public void testFindAll() {
        List<Course> courses = courseRepository.findAll();
        assertThat(courses).isNotNull();
        // At least the sample course should exist
        assertThat(courses.size()).isGreaterThanOrEqualTo(1);
    }

    @Test
    public void testCreateAndFind() {
        Course course = new Course();
        course.setTitle("Test Course");
        course.setDescription("Test Description");
        course.setCreatedBy(1);

        int result = courseRepository.create(course);
        assertThat(result).isEqualTo(1);

        // Find the created course by checking all courses
        List<Course> allCourses = courseRepository.findAll();
        Course found = allCourses.stream()
                .filter(c -> c.getTitle().equals("Test Course"))
                .findFirst()
                .orElse(null);
        assertThat(found).isNotNull();
        assertThat(found.getDescription()).isEqualTo("Test Description");
    }
}

