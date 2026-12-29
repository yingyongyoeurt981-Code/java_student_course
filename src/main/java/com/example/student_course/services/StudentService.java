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

@Service                                   // ប្រាប់ Spring ថា Class នេះជាស្រទាប់ Business Logic (Service Bean)
@RequiredArgsConstructor                   // Lombok: បង្កើត Constructor ដោយស្វ័យប្រវត្តិសម្រាប់ Field "final" ទាំងពីរ (Constructor Injection)
public class StudentService {

    // Spring បញ្ចូល (Inject) Repository ទាំងពីរដោយស្វ័យប្រវត្តិ ព្រោះ Student ជាអ្នកគ្រប់គ្រងការភ្ជាប់/ផ្តាច់មុខវិជ្ជា
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    // @Transactional៖ បើក Transaction & Persistence Context (បើជោគជ័យ ➔ Flush & Commit, បើមាន Error ➔ Rollback)
    @Transactional
    public Student createStudent(Student student) {
        // ដោយសារ student ថ្មីមាន id == null ➔ Spring Data JPA ហៅ persist() ➔ Hibernate បាញ់ SQL INSERT ចូលតារាង students
        return studentRepository.save(student);
    }

    // readOnly = true៖ បិទ Dirty Checking និងមិនបាច់ថត Snapshot ក្នុង RAM ➔ អានទិន្នន័យលឿន និងស៊ី RAM តិច
    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        // ប្រើ JPQL LEFT JOIN FETCH ដើម្បីទាញសិស្សទាំងអស់ព្រមទាំងមុខវិជ្ជាក្នុង SQL តែ ១ ដងគត់ (ជៀសវាង N+1 Query)
        return studentRepository.findAllWithcourse();
    }

    @Transactional(readOnly = true)
    public Student getStudentByID(Long id) {
        // ទាញសិស្ស ១ នាក់តាម ID ព្រមទាំងមុខវិជ្ជា; បើរកមិនឃើញ ➔ បោះ RuntimeException បញ្ឈប់ភ្លាម
        return studentRepository.findByIdWithcourse(id)
                .orElseThrow(() -> new RuntimeException("Student Not Found!!"));
    }

    @Transactional
    public Student addcourseToStudent(Long studentId, Long courseId) {
        // ១. ទាញសិស្ស (Managed Entity) ព្រមទាំងបញ្ជីមុខវិជ្ជាចាស់ចូល Persistence Context
        Student student = studentRepository.findByIdWithcourse(studentId)
                .orElseThrow(() -> new RuntimeException("Student not Found"));

        // ២. ទាញមុខវិជ្ជា (Managed Entity) តាម findById ធម្មតា (LAZY ➔ មិនទាញបញ្ជីសិស្សផ្សេងៗមកនាំយឺតទេ)
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("course not found!!"));

        // ៣. ប្រើ Helper Method ដើម្បីភ្ជាប់ទាំងសងខាង (Student ជា Owning Side ➔ Hibernate នឹង INSERT ចូលតារាង student_course)
        student.addcourse(course);

        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long id, Student updatedStudent) {
        // ១. ទាញទិន្នន័យសិស្សចាស់ពី Database (Managed Entity) ដើម្បីកែប្រែលើជួរ id ដើម មិនឱ្យបង្កើតសិស្សថ្មីជាន់គ្នា
        Student existingStudent = studentRepository.findByIdWithcourse(id)
                .orElseThrow(() -> new RuntimeException("Student Not Found!!"));

        // ២. កែឈ្មោះសិស្សក្នុង RAM (Hibernate តាមដានការផ្លាស់ប្តូរដោយ Dirty Checking ហើយបាញ់ SQL UPDATE ពេល Flush)
        existingStudent.setName(updatedStudent.getName());

        // ៣. បើក្នុង JSON Request មានផ្ញើបញ្ជី "course" មកជាមួយ ទើបធ្វើការ Update មុខវិជ្ជា (បើមិនផ្ញើ ➔ រក្សាមុខវិជ្ជាចាស់ទុកដដែល)
        if (updatedStudent.getCourse() != null) {
            /*
             * ក. ផ្តាច់មុខវិជ្ជាចាស់ៗចេញពីសិស្សសិន៖
             *    - ប្រើ new HashSet<>(...) ដើម្បីចម្លងបញ្ជីដាច់ដោយឡែកសម្រាប់ Loop ការពារ Error ConcurrentModificationException
             *    - ដកចេញទាំងសងខាង (Owning Side + Inverse Side) ឱ្យទាំង Database និង RAM Sync គ្នា
             */
            new HashSet<>(existingStudent.getCourse()).forEach(oldCourse -> {
                existingStudent.getCourse().remove(oldCourse);
                oldCourse.getStudent().remove(existingStudent);
            });

            /*
             * ខ. ភ្ជាប់មុខវិជ្ជាថ្មីចូលសិស្សវិញ៖
             *    - Object Course "c" ដែលមកពី JSON មានស្ថានភាពជា Detached (Hibernate មិនស្គាល់ទេ)
             *    - ត្រូវទាញ "managedCourse" ចេញពី Database តាម c.getId() ជាមុនសិន ដើម្បី៖
             *      ១) ការពារ Error "detached entity passed to persist"
             *      ២) ភ្ជាប់តែក្នុងតារាង student_course ដោយមិនកែជាន់ឈ្មោះមុខវិជ្ជារួមរបស់សិស្សផ្សេងក្នុងតារាង courses
             */
            for (Course c : updatedStudent.getCourse()) {
                Course managedCourse = courseRepository.findById(c.getId())
                        .orElseThrow(() -> new RuntimeException("Course Not Found: " + c.getId()));
                existingStudent.addcourse(managedCourse);
            }
        }

        // ៤. រក្សាទុកការកែប្រែ (ពេលចប់ @Transactional ➔ Hibernate ធ្វើ Flush បាញ់ SQL ទាំងអស់ទៅ PostgreSQL រួច Commit)
        //    (បើក្នុង Loop រក Course ID ណាមួយមិនឃើញ ➔ លោត Exception ហើយ Rollback ការកែឈ្មោះ និងការផ្តាច់មុខវិជ្ជាចាស់វិញទាំងអស់!)
        return studentRepository.save(existingStudent);
    }

    @Transactional
    public Student removecourseFromStudent(Long studentId, Long courseId) {
        // ១. ទាញសិស្ស និងមុខវិជ្ជាដែលត្រូវផ្តាច់ចេញពីគ្នា
        Student student = studentRepository.findByIdWithcourse(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found11"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("course not Found!!"));

        // ២. ផ្តាច់ទំនាក់ទំនងទាំងសងខាង ➔ Hibernate បាញ់ SQL DELETE តែជួរទំនាក់ទំនងក្នុងតារាង student_course (មិនលុប Course ទេ)
        student.removecourse(course);

        return studentRepository.save(student);
    }

    @Transactional
    public void deleteStudent(Long studentId) {
        // ១. ទាញសិស្សព្រមទាំងមុខវិជ្ជាទាំងអស់ដែលសិស្សនេះកំពុងរៀន
        Student student = studentRepository.findByIdWithcourse(studentId)
                .orElseThrow(() -> new RuntimeException("Student Not Found!!"));

        // ២. ផ្តាច់មុខវិជ្ជាទាំងអស់ចេញពីសិស្ស (លុបជួរក្នុងតារាង student_course)
        //    ដោយសារ Student ជា Owning Side (@JoinTable) ការហៅ .clear() ផ្ទាល់លើ student.getCourse() គឺគ្រប់គ្រាន់ឱ្យ Hibernate ដឹងភ្លាម
        student.getCourse().clear();

        // ៣. លុបសិស្សចេញពីតារាង students ដោយសុវត្ថិភាព (មិនលុបមុខវិជ្ជាក្នុងតារាង courses ទេ ព្រោះយើងមិនបានដាក់ CascadeType.REMOVE)
        studentRepository.delete(student);
    }
}