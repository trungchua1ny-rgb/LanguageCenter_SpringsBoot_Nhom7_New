package com.langcenter.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "grades")
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    // Khôi phục lại tên bài thi dạng text (String)
    @Column(name = "exam_name", nullable = false, length = 100)
    private String examName;

    @Column(nullable = false)
    private double score;

    @Column(name = "max_score", nullable = false)
    private double maxScore = 10.0;

    @Column(name = "exam_date")
    private LocalDate examDate;

    private String note;

    public Grade() {}

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public Enrollment getEnrollment() { return enrollment; }
    public void setEnrollment(Enrollment enrollment) { this.enrollment = enrollment; }
    
    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }
    
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    
    public double getMaxScore() { return maxScore; }
    public void setMaxScore(double maxScore) { this.maxScore = maxScore; }
    
    public LocalDate getExamDate() { return examDate; }
    public void setExamDate(LocalDate examDate) { this.examDate = examDate; }
    
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    // Helpers
    public String getStudentName() {
        return (enrollment != null && enrollment.getStudent() != null) ? enrollment.getStudent().getFullName() : "Khách";
    }

    public String getFormattedExamDate() {
        return examDate != null ? examDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "";
    }

    public int getScorePercent() {
        return maxScore == 0 ? 0 : (int) Math.round((score / maxScore) * 100);
    }

    public String getRank() {
        int percent = getScorePercent();
        if (percent >= 80) return "Giỏi";
        if (percent >= 65) return "Khá";
        if (percent >= 50) return "Trung bình";
        return "Yếu";
    }

    public String getRankBadgeClass() {
        int percent = getScorePercent();
        if (percent >= 80) return "bg-success";
        if (percent >= 65) return "bg-primary";
        if (percent >= 50) return "bg-warning text-dark";
        return "bg-danger";
    }
}