package com.example.student_course.services;

import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.student_course.entity.Course;
import com.example.student_course.repository.CourseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    @Transactional
    public Course createcourse(Course course) {
        return courseRepository.save(course);
    }

    @Transactional(readOnly = true)
    public List<Course> getAllcourse() {
        return courseRepository.findAllWithStudents();

    }

    @Transactional(readOnly = true)
    public Course getcourseByIcourse(Long id) {
        return courseRepository.findByIdWithStudents(id).orElseThrow(() -> new RuntimeException("course not found!!"));
    }

    @Transactional
    public Course updateCourse(Long id, Course updatedCourse) {
        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course Not Found!!"));

        // កែតែឈ្មោះមុខវិជ្ជា (ប្តូរ setTitle/getTitle ឱ្យត្រូវតាមឈ្មោះ Field ក្នុង Course.java របស់អ្នក)
        existingCourse.setTitle(updatedCourse.getTitle());

        return courseRepository.save(existingCourse);
    }

    @Transactional
    public void deletecourse(Long courseId) {
        Course course = courseRepository.findByIdWithStudents(courseId).orElseThrow(() -> new RuntimeException("Student Not found!"));
        new HashSet<>(course.getStudent()).forEach(student -> student.removecourse(course));
        courseRepository.delete(course);

    }
}
