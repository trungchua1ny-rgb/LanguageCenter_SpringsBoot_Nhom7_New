package com.langcenter.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "enrollments")
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @Column(name = "enrolled_date")
    private LocalDate enrolledDate;

    @Column(name = "payment_status", nullable = false, length = 20)
    private String paymentStatus = "pending";
    // 'pending' | 'paid' | 'refunded' | 'cancelled'

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(columnDefinition = "TEXT")
    private String note;

    public Enrollment() {}

    // ── Getters & Setters ─────────────────────────────────
    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public User getStudent()              { return student; }
    public void setStudent(User student)  { this.student = student; }

    public SchoolClass getSchoolClass()               { return schoolClass; }
    public void setSchoolClass(SchoolClass schoolClass) { this.schoolClass = schoolClass; }

    public LocalDate getEnrolledDate()                    { return enrolledDate; }
    public void setEnrolledDate(LocalDate enrolledDate)   { this.enrolledDate = enrolledDate; }

    public String getPaymentStatus()                      { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus)    { this.paymentStatus = paymentStatus; }

    public LocalDateTime getPaidAt()                  { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt)       { this.paidAt = paidAt; }

    public String getNote()               { return note; }
    public void setNote(String note)      { this.note = note; }

    // ── Helpers — dùng trong Thymeleaf thay cho field join cũ ──
    public String getStudentName() {
        return student != null ? student.getFullName() : "";
    }

    public String getClassName() {
        return schoolClass != null ? schoolClass.getClassName() : "";
    }

    public String getCourseName() {
        return schoolClass != null ? schoolClass.getCourseName() : "";
    }

    public double getTuitionFee() {
        return schoolClass != null && schoolClass.getCourse() != null
            ? schoolClass.getCourse().getTuitionFee() : 0;
    }

    public String getLevelName() {
        return schoolClass != null && schoolClass.getCourse() != null
            ? schoolClass.getCourse().getLevelName() : "";
    }

    public String getClassStatus() {
        return schoolClass != null ? schoolClass.getStatus() : "";
    }

    public boolean isAvailable() {
        return schoolClass != null
            && schoolClass.getCourse() != null
            && schoolClass.getCourse().getMaxStudents() > 0;
    }
}
