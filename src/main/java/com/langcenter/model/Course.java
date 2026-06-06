package com.langcenter.model;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Quan hệ với Level
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id", nullable = false)
    private Level level;

    // Quan hệ với Teacher (User)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private User teacher;

    @Column(name = "duration_weeks", nullable = false)
    private int durationWeeks = 12;

    @Column(name = "tuition_fee", nullable = false)
    private double tuitionFee;

    @Column(name = "max_students", nullable = false)
    private int maxStudents = 20;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public Course() {}

    // ── Getters & Setters ─────────────────────────────────
    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public String getName()               { return name; }
    public void setName(String name)      { this.name = name; }

    public String getDescription()                    { return description; }
    public void setDescription(String description)    { this.description = description; }

    public Level getLevel()               { return level; }
    public void setLevel(Level level)     { this.level = level; }

    public User getTeacher()              { return teacher; }
    public void setTeacher(User teacher)  { this.teacher = teacher; }

    public int getDurationWeeks()                   { return durationWeeks; }
    public void setDurationWeeks(int durationWeeks) { this.durationWeeks = durationWeeks; }

    public double getTuitionFee()                   { return tuitionFee; }
    public void setTuitionFee(double tuitionFee)    { this.tuitionFee = tuitionFee; }

    public int getMaxStudents()                     { return maxStudents; }
    public void setMaxStudents(int maxStudents)     { this.maxStudents = maxStudents; }

    public boolean isActive()                 { return active; }
    public void setActive(boolean active)     { this.active = active; }

    // ── Helper — dùng trong Thymeleaf thay cho levelName, teacherName ──
    public String getLevelName() {
        return level != null ? level.getName() : "";
    }

    public String getTeacherName() {
        return teacher != null ? teacher.getFullName() : "Chưa phân công";
    }

    public int getLevelId() {
        return level != null ? level.getId() : 0;
    }

    public int getTeacherId() {
        return teacher != null ? teacher.getId() : 0;
    }
}
