package com.example.student_course.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.student_course.entity.Course;

/*
 * Interface សម្រាប់ទំនាក់ទំនងជាមួយតារាង "courses" ក្នុង PostgreSQL
 * - extends JpaRepository<Course, Long>៖ Spring Data JPA បង្កើត Method CRUD ឱ្យស្រាប់ដោយស្វ័យប្រវត្តិ
 *   (ដូចជា save, findById, findAll, deleteById...) ដោយមិនបាច់សរសេរកូដអនុវត្តផ្ទាល់ទេ
 * - Course៖ ជាឈ្មោះ Entity Class ដែលត្រូវគ្រប់គ្រង
 * - Long៖ ជាប្រភេទទិន្នន័យរបស់ Primary Key (@Id) ក្នុង Course
 */
public interface CourseRepository extends JpaRepository<Course, Long> {

    /*
     * ទាញមុខវិជ្ជា ១ តាម ID ព្រមទាំងបញ្ជីសិស្សទាំងអស់ក្នុង Query តែ ១ ដង (សរសេរជាភាសា JPQL មិនមែន SQL ធម្មតាទេ)
     * - Course c / c.student៖ សំដៅលើឈ្មោះ Java Class និងឈ្មោះអថេរក្នុង Course.java (មិនមែនឈ្មោះតារាង DB ទេ)
     * - LEFT JOIN៖ ទោះបីមុខវិជ្ជានោះមិនទាន់មានសិស្សរៀនសោះ ក៏នៅតែទាញ Course មកបង្ហាញដែរ (បើ INNER JOIN នឹងលាក់ចោល)
     * - FETCH៖ បញ្ជាជាន់លើ FetchType.LAZY ឱ្យ Hibernate ទាញបញ្ជីសិស្សមកភ្លាមៗក្នុង SQL តែ ១ ដង
     *          ➔ ជៀសវាងបញ្ហា N+1 Query (យឺត) និង LazyInitializationException
     * - WHERE c.id = :id៖ ច្រោះយកតាមលេខ ID ដោយភ្ជាប់តម្លៃពី @Param("id")
     */
    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.student WHERE c.id = :id")
    // Optional<Course>៖ ប្រអប់ការពារ NullPointerException ក្នុងករណីរក ID មុខវិជ្ជាមិនឃើញ (អាចប្រើ .orElseThrow() ក្នុង Service)
    Optional<Course> findByIdWithStudents(@Param("id") Long id);

    /*
     * ទាញមុខវិជ្ជាទាំងអស់ក្នុង Database ព្រមទាំងបញ្ជីសិស្សរបស់មុខវិជ្ជានីមួយៗក្នុង SQL តែ ១ ដង
     * - DISTINCT៖ បង្រួម Object Course ដែលជាន់គ្នាមកនៅត្រឹម ១ វិញ (ព្រោះពេល LEFT JOIN មុខវិជ្ជា ១ ដែលមានសិស្ស ៣ នាក់
     *             PostgreSQL នឹងបោះលទ្ធផលមក ៣ ជួរ ដូច្នេះ DISTINCT ជួយកុំឱ្យចេញ Course ដដែលៗ ៣ ដងក្នុង List)
     */
    @Query("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.student")
    List<Course> findAllWithStudents();

    // Spring Data JPA បង្កើត SQL "SELECT * FROM courses WHERE title = ?" ឱ្យស្វ័យប្រវត្តិ
    Optional<Course> findByTitle(String title);
}