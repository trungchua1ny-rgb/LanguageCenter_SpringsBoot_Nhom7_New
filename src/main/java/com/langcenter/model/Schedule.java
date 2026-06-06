package com.langcenter.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import java.time.LocalTime;

@Entity
@Table(name = "schedules")
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "day_of_week", nullable = false, length = 3)
    private String dayOfWeek;

    @Column(name = "start_time", nullable = false)
    private String startTime; // Định dạng "HH:mm"

    @Column(name = "end_time", nullable = false)
    private String endTime;   // Định dạng "HH:mm"

    public Schedule() {}

    // ── Getters & Setters ─────────────────────────────────
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public SchoolClass getSchoolClass() { return schoolClass; }
    public void setSchoolClass(SchoolClass schoolClass) { this.schoolClass = schoolClass; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    // ── Validation logic (Để không bị lỗi chk_time) ───────
    @AssertTrue(message = "Giờ kết thúc phải sau giờ bắt đầu")
    public boolean isTimeValid() {
        if (startTime == null || endTime == null) return true;
        try {
            LocalTime start = LocalTime.parse(startTime);
            LocalTime end = LocalTime.parse(endTime);
            return end.isAfter(start);
        } catch (Exception e) {
            return false;
        }
    }

    // ── Helpers ───────────────────────────────────────────
    public String getClassName() { return schoolClass != null ? schoolClass.getClassName() : ""; }
    public String getCourseName() { return schoolClass != null ? schoolClass.getCourseName() : ""; }
    
    public String getDayOfWeekVi() {
        if (dayOfWeek == null) return "";
        return switch (dayOfWeek) {
            case "Mon" -> "Thứ Hai"; case "Tue" -> "Thứ Ba";
            case "Wed" -> "Thứ Tư"; case "Thu" -> "Thứ Năm";
            case "Fri" -> "Thứ Sáu"; case "Sat" -> "Thứ Bảy";
            case "Sun" -> "Chủ Nhật"; default -> dayOfWeek;
        };
    }
}