package com.example.student_course.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.student_course.entity.Student;

public interface  StudentRepository extends JpaRepository<Student, Long>  {
    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.course WHERE s.id=:id")
    Optional<Student> findByIdWithcourse(@Param("id") Long id);

    @Query("SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.course")
    List<Student> findAllWithcourse();
}
