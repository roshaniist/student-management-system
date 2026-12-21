
package com.school.sms.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "class_rooms",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_class_section_year",
                        columnNames = {
                                "class_name",
                                "section",
                                "academic_year"
                        }
                )
        }
)
public class ClassRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_name", nullable = false, length = 30)
    private String className;

    @Column(nullable = false, length = 10)
    private String section;

    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(nullable = false)
    private Boolean active = true;

    // All teachers assigned to this classroom
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "teacher_classroom_assignments",
            joinColumns = @JoinColumn(name = "classroom_id"),
            inverseJoinColumns = @JoinColumn(name = "teacher_id"),
            uniqueConstraints = {
                    @UniqueConstraint(
                            name = "uk_teacher_classroom",
                            columnNames = {"teacher_id", "classroom_id"}
                    )
            }
    )
    private Set<Teacher> teachers = new HashSet<>();

    // Designated class teacher
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_teacher_id")
    private Teacher classTeacher;

    public ClassRoom() {
    }

    public ClassRoom(String className, String section,
                     String academicYear, Integer capacity) {
        this.className = className;
        this.section = section;
        this.academicYear = academicYear;
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Set<Teacher> getTeachers() {
        return teachers;
    }

    public void setTeachers(Set<Teacher> teachers) {
        this.teachers = teachers;
    }

    public Teacher getClassTeacher() {
        return classTeacher;
    }

    public void setClassTeacher(Teacher classTeacher) {
        this.classTeacher = classTeacher;
    }
}
