package com.langcenter.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "room_name")
    private String roomName;

    // Quan trọng: Định nghĩa mappedBy để Hibernate không tự tạo khóa ngoại ngược
    @OneToMany(mappedBy = "room")
    private List<Schedule> schedules;

    public Room() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
}