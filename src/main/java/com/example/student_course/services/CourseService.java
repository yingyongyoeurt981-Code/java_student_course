package com.example.student_course.services;

import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.student_course.entity.Course;
import com.example.student_course.repository.CourseRepository;

import lombok.RequiredArgsConstructor;

@Service                                   // ប្រាប់ Spring ថា Class នេះជាស្រទាប់ Business Logic (Service Bean)
@RequiredArgsConstructor                   // Lombok: បង្កើត Constructor ដោយស្វ័យប្រវត្តិសម្រាប់ Field ដែលមានពាក្យ "final" (Constructor Injection)
public class CourseService {

    // ប្រើ private final ជាមួយ @RequiredArgsConstructor (Best Practice ល្អជាងប្រើ @Autowired លើ Field)
    // Spring នឹងបញ្ចូល (Inject) CourseRepository មកឱ្យដោយស្វ័យប្រវត្តិពេល Start Server
    private final CourseRepository courseRepository;

    // @Transactional៖ បើក Transaction និង Persistence Context (បើដំណើរការជោគជ័យ ➔ Commit, បើមាន Error ➔ Rollback)
    @Transactional
    public Course createcourse(Course course) {
        // ដោយសារ course ថ្មីមាន id == null ➔ Spring Data JPA ហៅ persist() ➔ Hibernate បាញ់ SQL INSERT ចូលតារាង courses
        return courseRepository.save(course);
    }

    // readOnly = true៖ ប្រាប់ Hibernate ឱ្យបិទ Dirty Checking និងមិនបាច់ថត Snapshot ទុកក្នុង RAM ទេ ➔ អានទិន្នន័យលឿន និងស៊ី RAM តិច
    @Transactional(readOnly = true)
    public List<Course> getAllcourse() {
        // ប្រើ JPQL LEFT JOIN FETCH ដើម្បីទាញ Course ទាំងអស់ព្រមទាំងសិស្សក្នុង SQL តែ ១ ដងគត់ (ជៀសវាង N+1 Query)
        return courseRepository.findAllWithStudents();
    }

    @Transactional(readOnly = true)
    public Course getcourseByIcourse(Long id) {
        // ទាញមុខវិជ្ជា ១ តាម ID ព្រមទាំងសិស្ស; បើ Optional ទទេ (រកមិនឃើញ) ➔ បោះ Exception បញ្ឈប់ភ្លាម
        return courseRepository.findByIdWithStudents(id)
                .orElseThrow(() -> new RuntimeException("course not found!!"));
    }

    @Transactional
    public Course updateCourse(Long id, Course updatedCourse) {
        // ប្រើ findById(id) ធម្មតា (មិនប្រើ findByIdWithStudents ទេ) ព្រោះដោយសារ FetchType.LAZY
        // យើងគ្រាន់តែកែឈ្មោះមុខវិជ្ជា មិនចាំបាច់ទាញសិស្សទាំងអស់មកចូល RAM ឱ្យយឺតឡើយ!
        // existingCourse ស្ថិតក្នុងស្ថានភាព Managed Entity (Hibernate កំពុងតាមដានក្នុង Persistence Context)
        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course Not Found!!"));

        // កែតែឈ្មោះមុខវិជ្ជាក្នុង RAM (Hibernate នឹងដឹងតាម Dirty Checking ហើយបាញ់ SQL UPDATE ពេល Flush/Commit)
        existingCourse.setTitle(updatedCourse.getTitle());

        return courseRepository.save(existingCourse);
    }

    @Transactional
    public void deletecourse(Long courseId) {
        // ១. ទាញ Course ព្រមទាំងសិស្សទាំងអស់ដែលកំពុងរៀនមុខវិជ្ជានេះចូលមក Persistence Context
        Course course = courseRepository.findByIdWithStudents(courseId)
                .orElseThrow(() -> new RuntimeException("Student Not found!"));

        /*
         * ២. ផ្តាច់ទំនាក់ទំនងចេញពីតារាងកណ្តាល student_course ជាមុនសិន៖
         *    - ហេតុអ្វីប្រើ new HashSet<>(course.getStudent())? ដើម្បីចម្លងបញ្ជីដាច់ដោយឡែកសម្រាប់ Loop អាន
         *      ការពារ Error ConcurrentModificationException ពេលកំពុង Loop ផង ហើយលុបធាតុចេញពី Set ដើមផង
         *    - ហេតុអ្វីត្រូវហៅ student.removecourse(course)? ព្រោះ Student គឺជា Owning Side (@JoinTable)
         *      ទាល់តែលុបតាម Student ទើប Hibernate បាញ់ SQL DELETE ចេញពីតារាង student_course (ការពារ Foreign Key Error)
         */
        new HashSet<>(course.getStudent()).forEach(student -> student.removecourse(course));

        // ៣. ក្រោយផ្តាច់ទំនាក់ទំនងអស់ហើយ ទើបលុបមុខវិជ្ជាចេញពីតារាង courses ដោយសុវត្ថិភាព (មិនប៉ះពាល់សិស្សទេ)
        courseRepository.delete(course);
    }
}