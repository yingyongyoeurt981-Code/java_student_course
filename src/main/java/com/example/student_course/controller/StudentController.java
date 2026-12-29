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

@RestController                            // ផ្គុំ @Controller + @ResponseBody៖ ទទួល HTTP Request និងបំប្លែង Java Object ➔ JSON Response ស្វ័យប្រវត្តិ (តាម Jackson)
@RequestMapping("/api/students")           // កំណត់ URL គោល (Base Path) ឱ្យគ្រប់ Endpoint ក្នុង Class នេះផ្តើមដោយ "/api/students"
@RequiredArgsConstructor                   // Lombok: បង្កើត Constructor ដោយស្វ័យប្រវត្តិសម្រាប់ Field "final" (Constructor Injection)
public class StudentController {

    // Spring បញ្ចូល (Inject) StudentService មកឱ្យស្វ័យប្រវត្តិ (Controller គ្រាន់តែទទួល/បញ្ជូន Request មិនសរសេរ Business Logic ទេ)
    private final StudentService studentService;

    /*
     * ១. CREATE: POST http://localhost:8080/api/students
     * - @RequestBody៖ ប្រាប់ Jackson ឱ្យបំប្លែង JSON ពី Postman ➔ Object Student (Deserialization)
     * - HttpStatus.CREATED (201)៖ លេខកូដស្តង់ដារ REST API បញ្ជាក់ថា «បង្កើតសិស្សថ្មីជោគជ័យ»
     */
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentService.createStudent(student));
    }

    /*
     * ២. READ ALL: GET http://localhost:8080/api/students
     * - ResponseEntity.ok(...)៖ ផ្ញើ HTTP Status 200 OK ព្រមទាំងបញ្ជី Student ទាំងអស់ជាទម្រង់ JSON Array
     */
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudent() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    /*
     * ៣. READ BY ID: GET http://localhost:8080/api/students/{id} (ឧ. /api/students/3)
     * - @PathVariable៖ ចាប់យកតម្លៃ {id} ពីលើ URL មកដាក់ចូលអថេរ Long id
     */
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentByID(id));
    }

    /*
     * ៤. ENROLL (ភ្ជាប់មុខវិជ្ជាចូលសិស្ស): POST http://localhost:8080/api/students/{studentId}/course/{courseId}
     * - ប្រើទម្រង់ Nested Resource URL តាមស្តង់ដារ RESTful ដើម្បីបង្ហាញទំនាក់ទំនង Many-to-Many (មិនបាច់ផ្ញើ JSON Body ទេ)
     * - @PathVariable ២ កន្លែង៖ ចាប់យកទាំង studentId និង courseId ពីលើ URL ទៅបន្ថែមជួរថ្មីក្នុងតារាងកណ្តាល student_course
     * - ផ្ញើ HTTP 200 OK ព្រមទាំងព័ត៌មានសិស្សដែលមានមុខវិជ្ជាថ្មីរួចរាល់ត្រឡប់ទៅវិញ
     */
    @PostMapping("/{studentId}/course/{courseId}")
    public ResponseEntity<Student> addcourse(
            @PathVariable Long studentId, @PathVariable Long courseId
    ) {
        return ResponseEntity.ok(studentService.addcourseToStudent(studentId, courseId));
    }

    /*
     * ៥. UPDATE: PUT http://localhost:8080/api/students/{id}
     * - ប្រើទាំង @PathVariable (ID សិស្សដែលត្រូវកែ) និង @RequestBody (ឈ្មោះថ្មី និង/ឬ បញ្ជីមុខវិជ្ជាថ្មីពី JSON)
     * - កែឈ្មោះក្នុងតារាង students និង Update ទំនាក់ទំនងក្នុងតារាង student_course (មិនប្តូរឈ្មោះមុខវិជ្ជាក្នុងតារាង courses ទេ)
     */
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudentById(@PathVariable Long id, @RequestBody Student student) {
        return ResponseEntity.ok(studentService.updateStudent(id, student));
    }

    /*
     * ៦. UNENROLL (ផ្តាច់មុខវិជ្ជាចេញពីសិស្ស): DELETE http://localhost:8080/api/students/{studentId}/course/{courseId}
     * - លុបតែជួរទំនាក់ទំនងក្នុងតារាងកណ្តាល student_course (មិនលុបសិស្ស និងមិនលុបមុខវិជ្ជាចេញពី Database ទេ)
     * - ផ្ញើ HTTP 200 OK ជាមួយ Object Student ថ្មី (ខុសពី deleteStudent ខាងក្រោមដែលផ្ញើ 204) ដើម្បីឱ្យ Client ឃើញបញ្ជីមុខវិជ្ជាដែលនៅសល់ភ្លាម
     */
    @DeleteMapping("/{studentId}/course/{courseId}")
    public ResponseEntity<Student> removecourse(
            @PathVariable Long studentId, @PathVariable Long courseId
    ) {
        return ResponseEntity.ok(studentService.removecourseFromStudent(studentId, courseId));
    }

    /*
     * ៧. DELETE STUDENT (លុបសិស្សទាំងស្រុង): DELETE http://localhost:8080/api/students/{id}
     * - ផ្តាច់មុខវិជ្ជាទាំងអស់ក្នុង student_course រួចលុបសិស្សចេញពីតារាង students
     * - ResponseEntity<Void> + .noContent().build()៖ ផ្ញើ HTTP Status 204 No Content (លុបជោគជ័យ និងគ្មាន Body ផ្ញើត្រឡប់វិញទេ)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}