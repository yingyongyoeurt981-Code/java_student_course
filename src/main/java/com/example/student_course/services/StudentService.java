package com.example.student_course.services;

import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.student_course.entity.Course;
import com.example.student_course.entity.Student;
import com.example.student_course.repository.CourseRepository;
import com.example.student_course.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public Student createStudent(Student student) {
        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAllWithcourse();
    }

    @Transactional(readOnly = true)
    public Student getStudentByID(Long id) {
        return studentRepository.findByIdWithcourse(id).orElseThrow(() -> new RuntimeException("Student Not Found!!"));
    }

    @Transactional
    public Student addcourseToStudent(Long studentId, Long courseId) {
        Student student = studentRepository.findByIdWithcourse(studentId).orElseThrow(() -> new RuntimeException("Student not Found"));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new RuntimeException("course not found!!"));

        student.addcourse(course);
        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long id, Student updatedStudent) {
        // ១. ទាញទិន្នន័យសិស្សចាស់ពី Database សិន (ដើម្បីរក្សា courses ដែលមានស្រាប់ទុកដដែល)
        Student existingStudent = studentRepository.findByIdWithcourse(id)
                .orElseThrow(() -> new RuntimeException("Student Not Found!!"));

        // ២. កែតែឈ្មោះ (ឬបន្ថែម Field ផ្សេងទៀតបើ Student របស់អ្នកមាន email, age...)
        existingStudent.setName(updatedStudent.getName());
        if (updatedStudent.getCourse() != null) {
        // ផ្តាច់មុខវិជ្ជាចាស់ៗចេញសិន
        new HashSet<>(existingStudent.getCourse()).forEach(oldCourse -> {
            existingStudent.getCourse().remove(oldCourse);
            oldCourse.getStudent().remove(existingStudent);
        });

        // ទាញមុខវិជ្ជាថ្មីចេញពី Database តាម id រួចភ្ជាប់ចូលសិស្សវិញ
        for (Course c : updatedStudent.getCourse()) {
            Course managedCourse = courseRepository.findById(c.getId())
                    .orElseThrow(() -> new RuntimeException("Course Not Found: " + c.getId()));
            existingStudent.addcourse(managedCourse);
        }
    }

        // ៣. រក្សាទុកការកែប្រែ
        return studentRepository.save(existingStudent);
    }

    @Transactional
    public Student removecourseFromStudent(Long studentId, Long courseId) {
        Student student = studentRepository.findByIdWithcourse(studentId).orElseThrow(() -> new RuntimeException("Student not found11"));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new RuntimeException("course not Found!!"));
        student.removecourse(course);
        return studentRepository.save(student);

    }

    @Transactional
    public void deleteStudent(Long studentId) {
        Student student = studentRepository.findByIdWithcourse(studentId).orElseThrow(() -> new RuntimeException("Student Not Found!!"));
        student.getCourse().clear();
        studentRepository.delete(student);
    }

}
