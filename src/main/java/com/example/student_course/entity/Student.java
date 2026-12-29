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

@Entity                                    // ប្រាប់ JPA/Hibernate ថា Class នេះតំណាងឱ្យតារាងមួយក្នុង Database
@Table(name = "students")                  // កំណត់ឈ្មោះតារាងក្នុង PostgreSQL ថា "students"
@Getter                                    // Lombok: បង្កើត Getter ទាំងអស់ (ប្រើ @Getter/@Setter ល្អជាង @Data ព្រោះមិនបង្កើត toString() ដែលអាចវិលជុំ)
@Setter                                    // Lombok: បង្កើត Setter ទាំងអស់
@AllArgsConstructor                        // Lombok: បង្កើត Constructor ដែលមាន Parameter គ្រប់ Field ទាំងអស់
@NoArgsConstructor                         // Lombok: បង្កើត Constructor ទទេ (ចាំបាច់សម្រាប់ Hibernate និង Jackson បំប្លែង JSON)
public class Student {

    @Id                                    // កំណត់ Field នេះជា Primary Key (សោរចម្បង) របស់តារាង
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ឱ្យ PostgreSQL បង្កើតលេខ ID កើនស្វ័យប្រវត្តិ (1, 2, 3...)
    private Long id;                       // ប្រើ Long (អក្សរធំ) ដើម្បីអាចទទួលតម្លៃ null មុនពេល Save ចូល Database

    private String name;                   // ឈ្មោះសិស្ស

    /*
     * ១. FetchType.LAZY៖ មិនទាន់ទាញបញ្ជីមុខវិជ្ជាពី Database ភ្លាមទេ លុះត្រាតែត្រូវការប្រើ (សន្សំ RAM, លឿន, ជៀសវាង N+1 Query)
     * ២. cascade = {PERSIST, MERGE}៖
     *    - PERSIST៖ ពេល Save សិស្សថ្មីដែលមានភ្ជាប់ Course ថ្មី វាជួយ INSERT Course នោះចូល Database ស្វ័យប្រវត្តិ
     *    - MERGE៖ ពេល Update សិស្ស វាជួយ Sync ស្ថានភាព Course ដែលភ្ជាប់មកជាមួយ
     *    - ហាមដាក់ REMOVE ឬ ALL៖ ដើម្បីការពារកុំឱ្យពេលលុបសិស្សម្នាក់ វាទៅលុបមុខវិជ្ជារួមរបស់សិស្សផ្សេងចោលអស់!
     */
    @ManyToMany(
        fetch = FetchType.LAZY,
        cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    /*
     * ភាគីគ្រប់គ្រង (Owning Side)៖ ជាអ្នកបង្កើត និងគ្រប់គ្រងតារាងកណ្តាល "student_course"
     * Hibernate ឆែកមើលតែក្នុង Set<Course> នេះទេ ដើម្បីសម្រេចចិត្ត INSERT ឬ DELETE ក្នុងតារាងកណ្តាល
     */
    @JoinTable(
        name = "student_course",                           // ឈ្មោះតារាងកណ្តាល (Join Table)
        joinColumns = @JoinColumn(name = "student_id"),    // Foreign Key របស់ Class នេះ (Student)
        inverseJoinColumns = @JoinColumn(name = "course_id") // Foreign Key របស់ Class ម្ខាងទៀត (Course)
    )
    @JsonIgnoreProperties("student")       // ផ្តាច់ JSON វិលជុំ (ពេលបង្ហាញមុខវិជ្ជា សូមរំលងអថេរ "student" នៅក្នុង Course)
    private Set<Course> course = new HashSet<>(); // ប្រើ Set ការពារមុខវិជ្ជាស្ទួន និង new HashSet<>() ការពារ NullPointerException

    // Helper Method សម្រាប់ភ្ជាប់មុខវិជ្ជា ដោយរក្សាភាគីទាំងពីរឱ្យ Sync គ្នាទាំង Database និង RAM
    public void addcourse(Course course) {
        this.course.add(course);           // ១. ប្រាប់ Hibernate (Owning Side) ឱ្យ INSERT ចូលតារាង student_course
        course.getStudent().add(this);     // ២. ធ្វើឱ្យទិន្នន័យក្នុង RAM (First-Level Cache) របស់ Course ស្គាល់សិស្សនេះភ្លាមដែរ
    }

    // Helper Method សម្រាប់ផ្តាច់មុខវិជ្ជាចេញពីសិស្ស ដោយដកចេញពីភាគីទាំងសងខាង
    public void removecourse(Course course) {
        this.course.remove(course);        // ១. ប្រាប់ Hibernate (Owning Side) ឱ្យ DELETE ជួរទំនាក់ទំនងចេញពី student_course
        course.getStudent().remove(this);  // ២. ដកសិស្សនេះចេញពីបញ្ជីក្នុង RAM របស់ Course ឱ្យត្រូវគ្នា
    }

    // បង្រៀន Java/HashSet ពីរបៀបប្រៀបធៀបថា Student ២ ដូចគ្នាឬអត់ ដោយផ្អែកលើលេខ ID
    // (Object o គឺជា Object ម្ខាងទៀតដែល HashSet បញ្ជូនមកឱ្យដោយស្វ័យប្រវត្តិពេលហៅ add/remove)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                      // ១. បើជា Object តែមួយនៅទីតាំង RAM ដូចគ្នា ➔ ដូចគ្នាភ្លាម
        if (!(o instanceof Student other)) return false; // ២. បើ o មិនមែនជា Student ទេ ➔ មិនដូចគ្នា (បើមែន ដាក់ឈ្មោះថា other)
        return id != null && id.equals(other.getId());   // ៣. ត្រូវមាន ID (មិន null) ហើយលេខ ID ដូចគ្នា ➔ ជាសិស្សតែម្នាក់
    }

    // កំណត់លេខថតក្នុង HashSet ឱ្យនៅថេរជានិច្ច (មិនប្តូរតាម ID)
    // ការពារកុំឱ្យ HashSet រកសិស្សមិនឃើញ ឬលុបមិនចេញ ពេល ID ប្តូរពី null ទៅជាលេខពិតក្រោយ Save ចូល Database
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}