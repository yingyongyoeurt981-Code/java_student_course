package com.example.student_course.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.student_course.entity.Student;

/*
 * Interface សម្រាប់ទំនាក់ទំនងជាមួយតារាង "students" ក្នុង PostgreSQL
 * - extends JpaRepository<Student, Long>៖ Spring Data JPA បង្កើត Method CRUD ឱ្យស្រាប់ដោយស្វ័យប្រវត្តិ
 *   (ដូចជា save, findById, findAll, deleteById...) ដោយមិនបាច់សរសេរកូដអនុវត្តផ្ទាល់ទេ
 * - Student៖ ជាឈ្មោះ Entity Class ដែលត្រូវគ្រប់គ្រង
 * - Long៖ ជាប្រភេទទិន្នន័យរបស់ Primary Key (@Id) ក្នុង Student
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    /*
     * ទាញសិស្ស ១ នាក់តាម ID ព្រមទាំងបញ្ជីមុខវិជ្ជាទាំងអស់ក្នុង Query តែ ១ ដង (សរសេរជាភាសា JPQL)
     * - Student s / s.course៖ សំដៅលើឈ្មោះ Java Class និងឈ្មោះអថេរ "course" ក្នុង Student.java (មិនមែនឈ្មោះតារាង DB ទេ)
     * - LEFT JOIN៖ ទោះបីសិស្សនោះមិនទាន់ចុះឈ្មោះរៀនមុខវិជ្ជាណាសោះ ក៏នៅតែទាញ Student មកបង្ហាញដែរ (បើ INNER JOIN នឹងលាក់ចោល)
     * - FETCH៖ បញ្ជាជាន់លើ FetchType.LAZY ឱ្យ Hibernate ទាញបញ្ជីមុខវិជ្ជាមកភ្លាមៗក្នុង SQL តែ ១ ដង
     *          ➔ ជៀសវាងបញ្ហា N+1 Query (យឺត) និង LazyInitializationException
     * - WHERE s.id = :id៖ ច្រោះយកតាមលេខ ID ដោយភ្ជាប់តម្លៃពី @Param("id")
     */
    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.course WHERE s.id = :id")
    // Optional<Student>៖ ប្រអប់ការពារ NullPointerException ក្នុងករណីរក ID សិស្សមិនឃើញ (អាចប្រើ .orElseThrow() ក្នុង Service)
    Optional<Student> findByIdWithcourse(@Param("id") Long id);

    /*
     * ទាញសិស្សទាំងអស់ក្នុង Database ព្រមទាំងបញ្ជីមុខវិជ្ជារបស់សិស្សម្នាក់ៗក្នុង SQL តែ ១ ដង
     * - DISTINCT៖ បង្រួម Object Student ដែលជាន់គ្នាមកនៅត្រឹម ១ វិញ (ព្រោះពេល LEFT JOIN សិស្ស ១ នាក់ដែលរៀន ៣ មុខវិជ្ជា
     *             PostgreSQL នឹងបោះលទ្ធផលមក ៣ ជួរ ដូច្នេះ DISTINCT ជួយកុំឱ្យចេញ Student ដដែលៗ ៣ ដងក្នុង List)
     */
    @Query("SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.course")
    List<Student> findAllWithcourse();
}