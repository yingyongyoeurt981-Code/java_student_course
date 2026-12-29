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

@Controller                                // (មិនចាំបាច់ដាក់ក៏បាន ព្រោះ @RestController មានផ្ទុក @Controller នៅខាងក្នុងស្រាប់ហើយ)
@RestController                            // ផ្គុំ @Controller + @ResponseBody៖ ទទួល HTTP Request និងបំប្លែង Java Object ➔ JSON Response ស្វ័យប្រវត្តិ (តាម Jackson)
@RequiredArgsConstructor                   // Lombok: បង្កើត Constructor ដោយស្វ័យប្រវត្តិសម្រាប់ Field "final" (Constructor Injection)
@RequestMapping("/api/courses")            // កំណត់ URL គោល (Base Path) ឱ្យគ្រប់ Endpoint ក្នុង Class នេះផ្តើមដោយ "/api/courses"
public class CourseController {

    // Spring បញ្ចូល (Inject) CourseService មកឱ្យស្វ័យប្រវត្តិ (Controller មិនហៅ Repository ផ្ទាល់ទេ ត្រូវឆ្លងកាត់ Service)
    private final CourseService courseervice;

    /*
     * ១. CREATE: POST http://localhost:8080/api/courses
     * - @RequestBody៖ ប្រាប់ Jackson ឱ្យបំប្លែង JSON ពី Postman ➔ Object Course (Deserialization)
     * - HttpStatus.CREATED (201)៖ លេខកូដស្តង់ដារ REST API បញ្ជាក់ថា «បង្កើតទិន្នន័យថ្មីជោគជ័យ»
     */
    @PostMapping
    public ResponseEntity<Course> createcourse(@RequestBody Course course) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseervice.createcourse(course));
    }

    /*
     * ២. READ ALL: GET http://localhost:8080/api/courses
     * - ResponseEntity.ok(...)៖ ផ្ញើ HTTP Status 200 OK ព្រមទាំងបញ្ជី Course ទាំងអស់ជាទម្រង់ JSON Array
     */
    @GetMapping
    public ResponseEntity<List<Course>> getAllcourse() {
        return ResponseEntity.ok(courseervice.getAllcourse());
    }

    /*
     * ៣. READ BY ID: GET http://localhost:8080/api/courses/{id} (ឧ. /api/courses/1)
     * - @PathVariable៖ ចាប់យកតម្លៃ {id} ពីលើ URL មកដាក់ចូលអថេរ Long id
     */
    @GetMapping("/{id}")
    public ResponseEntity<Course> getcourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseervice.getcourseByIcourse(id));
    }

    /*
     * ៤. UPDATE: PUT http://localhost:8080/api/courses/{id}
     * - ប្រើទាំង @PathVariable (យក ID មុខវិជ្ជាដែលត្រូវកែ) និង @RequestBody (យកទិន្នន័យថ្មីពី JSON)
     * - កែតែឈ្មោះមុខវិជ្ជាក្នុងតារាង courses រួចផ្ញើ HTTP 200 OK ព្រមទាំងទិន្នន័យថ្មីត្រឡប់វិញ
     */
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourseById(@PathVariable Long id, @RequestBody Course course) {
        return ResponseEntity.ok(courseervice.updateCourse(id, course));
    }

    /*
     * ៥. DELETE: DELETE http://localhost:8080/api/courses/{id}
     * - ResponseEntity<Void>៖ បញ្ជាក់ថា Response មិនមាន Body (JSON) ផ្ញើត្រឡប់ទៅវិញទេ
     * - .noContent().build()៖ ផ្ញើ HTTP Status 204 No Content (លេខកូដស្តង់ដារបញ្ជាក់ថា «លុបជោគជ័យ និងគ្មានទិន្នន័យបង្ហាញបន្ថែម»)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletecourse(@PathVariable Long id) {
        courseervice.deletecourse(id);
        return ResponseEntity.noContent().build();
    }
}