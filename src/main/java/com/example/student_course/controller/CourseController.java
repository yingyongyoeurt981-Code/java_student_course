package com.example.student_course.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.student_course.entity.Course;
import com.example.student_course.services.CourseService;

import lombok.RequiredArgsConstructor;

@Controller
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courseervice;

    @PostMapping
    public ResponseEntity<Course> createcourse(@RequestBody Course course) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseervice.createcourse(course));
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllcourse() {
        return ResponseEntity.ok(courseervice.getAllcourse());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getcourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseervice.getcourseByIcourse(id));
    }
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourseById(@PathVariable Long id,@RequestBody Course course){
        return ResponseEntity.ok(courseervice.updateCourse(id,course));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletecourse(@PathVariable Long id) {
        courseervice.deletecourse(id);
        return ResponseEntity.noContent().build();
    }
}
