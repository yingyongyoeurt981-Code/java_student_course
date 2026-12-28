package com.example.student_course.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.student_course.entity.Student;
import com.example.student_course.services.StudentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(student));
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudent() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentByID(id));
    }

    @PostMapping("/{studentId}/course/{courseId}")
    public ResponseEntity<Student> addcourse(
            @PathVariable Long studentId, @PathVariable Long courseId
    ) {
        return ResponseEntity.ok(studentService.addcourseToStudent(studentId, courseId));
    }
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudentById(@PathVariable Long id,@RequestBody Student student){
        return ResponseEntity.ok(studentService.updateStudent(id, student));
    }

    @DeleteMapping("/{studentId}/course/{courseId}")
    public ResponseEntity<Student> removecourse(
            @PathVariable Long studentId, @PathVariable Long courseId
    ) {
        return ResponseEntity.ok(studentService.removecourseFromStudent(studentId, courseId));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>deleteStudent(@PathVariable Long id){
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
    

}
