package com.langcenter.model;

import jakarta.persistence.*;

@Entity
@Table(name = "classes")
public class SchoolClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "class_name", nullable = false, length = 50)
    private String className;

    @Column(name = "start_date")
    private String startDate;

    @Column(name = "end_date")
    private String endDate;

    @Column(nullable = false, length = 20)
    private String status = "upcoming";
    // 'upcoming' | 'ongoing' | 'finished' | 'cancelled'

    @Column(columnDefinition = "TEXT")
    private String note;

    public SchoolClass() {}

    // ── Getters & Setters ─────────────────────────────────
    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public Course getCourse()             { return course; }
    public void setCourse(Course course)  { this.course = course; }

    public String getClassName()                  { return className; }
    public void setClassName(String className)    { this.className = className; }

    public String getStartDate()                  { return startDate; }
    public void setStartDate(String startDate)    { this.startDate = startDate; }

    public String getEndDate()                    { return endDate; }
    public void setEndDate(String endDate)        { this.endDate = endDate; }

    public String getStatus()                     { return status; }
    public void setStatus(String status)          { this.status = status; }

    public String getNote()                       { return note; }
    public void setNote(String note)              { this.note = note; }

    // ── Helpers — dùng trong Thymeleaf ───────────────────
    public String getCourseName() {
        return course != null ? course.getName() : "";
    }

    public String getTeacherName() {
        return course != null ? course.getTeacherName() : "Chưa phân công";
    }

    public int getCourseId() {
        return course != null ? course.getId() : 0;
    }
}
