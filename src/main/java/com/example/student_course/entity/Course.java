package com.example.student_course.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity                                    // ប្រាប់ JPA/Hibernate ថា Class នេះតំណាងឱ្យតារាងមួយក្នុង Database
@Data                                      // Lombok: បង្កើត Getter, Setter, toString() ស្វ័យប្រវត្តិ (ណែនាំឱ្យប្តូរជា @Getter & @Setter ដើម្បីការពារ toString() វិលជុំ)
@AllArgsConstructor                        // Lombok: បង្កើត Constructor ដែលមាន Parameter គ្រប់ Field ទាំងអស់
@NoArgsConstructor                         // Lombok: បង្កើត Constructor ទទេ (ចាំបាច់សម្រាប់ Hibernate និង Jackson អាន JSON)
@Table(name = "courses")                   // កំណត់ឈ្មោះតារាងក្នុង PostgreSQL ថា "courses"
public class Course {

    @Id                                    // កំណត់ Field នេះជា Primary Key (សោរចម្បង) របស់តារាង
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ឱ្យ PostgreSQL បង្កើតលេខ ID កើនស្វ័យប្រវត្តិ (1, 2, 3...)
    private Long id;                       // ប្រើ Long (អក្សរធំ) ដើម្បីអាចទទួលតម្លៃ null មុនពេល Save ចូល Database

    @Column(nullable = false, unique = true) // ហាមទទេ (NOT NULL) និងហាមដាក់ឈ្មោះមុខវិជ្ជាស្ទួនគ្នា (UNIQUE)
    private String title;

    /*
     * ១. mappedBy = "course"៖ ភាគីអាស្រ័យ (Inverse Side) យោងតាមអថេរ "course" ក្នុង Student.java (មិនបង្កើតតារាងកណ្តាលថ្មីទេ)
     * ២. ហេតុអ្វីប្រើ FetchType.LAZY (ហើយមិនប្រើ EAGER)?
     *    - ផ្តល់សិទ្ធិជ្រើសរើស៖ មិនបង្ខំទាញសិស្សមកភ្លាមទេ ➔ សន្សំ RAM និងដើរលឿនពេលគ្រាន់តែ Update ឬឆែកឈ្មោះ Course
     *    - ជៀសវាងបញ្ហា N+1 Query៖ ពេលត្រូវការទាំងសិស្ស យើងប្រើ LEFT JOIN FETCH ដើម្បីបាញ់ SQL តែ ១ ដងគត់ (លឿនជាង EAGER)
     *    - ការពារកុំឱ្យអូសទាញទិន្នន័យតារាងជាប់គ្នាពេញ Database ចូល RAM រហូតគាំង Server
     *    (ចំណាំ៖ ពេលតេស្ត GET ក្នុង Postman នៅតែឃើញសិស្សមកជាមួយ ព្រោះយើងប្រើ LEFT JOIN FETCH ឬដោយសារ
     *     យើង Return Entity ផ្ទាល់ ធ្វើឱ្យ Jackson ហៅ getStudent() លួចដាស់ LAZY ឱ្យទាញសិស្សមកបង្ហាញ)
     */
    @ManyToMany(mappedBy = "course", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("course")        // ផ្តាច់ JSON វិលជុំ (ពេលបង្ហាញសិស្ស សូមរំលងអថេរ "course" នៅក្នុង Student)
    private Set<Student> student = new HashSet<>(); // ប្រើ Set ការពារសិស្សស្ទួន និង new HashSet<>() ការពារ NullPointerException

    // បង្រៀន Java/HashSet ពីរបៀបប្រៀបធៀបថា Course ២ ដូចគ្នាឬអត់ ដោយផ្អែកលើលេខ ID
    // (Object o គឺជា Object ម្ខាងទៀតដែល HashSet បញ្ជូនមកឱ្យដោយស្វ័យប្រវត្តិពេលហៅ add/remove)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                     // ១. បើជា Object តែមួយនៅទីតាំង RAM ដូចគ្នា ➔ ដូចគ្នាភ្លាម
        if (!(o instanceof Course other)) return false; // ២. បើ o មិនមែនជា Course ទេ ➔ មិនដូចគ្នា (បើមែន ដាក់ឈ្មោះថា other)
        return id != null && id.equals(other.getId());  // ៣. ត្រូវមាន ID (មិន null) ហើយលេខ ID ដូចគ្នា ➔ ជាមុខវិជ្ជាតែមួយ
    }

    // កំណត់លេខថតក្នុង HashSet ឱ្យនៅថេរជានិច្ច (មិនប្តូរតាម ID)
    // ការពារកុំឱ្យ HashSet រកមុខវិជ្ជាមិនឃើញ ឬលុបមិនចេញ ពេល ID ប្តូរពី null ទៅជាលេខពិតក្រោយ Save ចូល Database
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}