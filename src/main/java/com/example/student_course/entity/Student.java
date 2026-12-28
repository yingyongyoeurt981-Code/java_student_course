package com.example.student_course.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name="students")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Student {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    
    private String name;

    @ManyToMany(
        fetch = FetchType.LAZY,
        cascade = {CascadeType.PERSIST,CascadeType.MERGE}
    )
    @JoinTable(
        name = "student_course",
        joinColumns = @JoinColumn(name="student_id"),       //FK របស់ Student
        inverseJoinColumns=@JoinColumn(name="course_id")    //FK របស់ course
    )

@JsonIgnoreProperties("student")
    private  Set<Course> course=new HashSet<>();

    // Helper method ដើម្បីរក្សាភាគីទាំងពីរឱ្យ Sync គ្នា
    public void addcourse(Course course){
        this.course.add(course);
        course.getStudent().add(this);

    }

    public void removecourse(Course course){
        this.course.remove(course);
        course.getStudent().remove(this);
    }

    //equal() និង hashCode() សំខាន់ណាស់ពេលប្រើ set (ពន្យល់នៅផ្នែកទី៣)
    @Override
    public boolean equals(Object o){
        if (this==o) return true;
        if (!(o instanceof Student other)) return false;
        return  id != null && id.equals(other.getId());
        
    }
    @Override
    public int hashCode(){
        return getClass().hashCode();
    }

}
