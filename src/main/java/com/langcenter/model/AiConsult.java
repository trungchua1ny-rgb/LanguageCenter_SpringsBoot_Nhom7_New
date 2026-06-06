package com.langcenter.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity ánh xạ bảng `ai_consults`.
 */
@Entity
@Table(name = "ai_consults")
public class AiConsult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "student_id", nullable = false)
    private int studentId;

    @Column(name = "user_message", columnDefinition = "TEXT", nullable = false)
    private String userMessage;

    @Column(name = "ai_response", columnDefinition = "LONGTEXT")
    private String aiResponse;

    @Column(name = "model_used", length = 50)
    private String modelUsed = "gemini-2.5-flash";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public AiConsult() {}

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getStudentId()                   { return studentId; }
    public void setStudentId(int studentId)     { this.studentId = studentId; }

    public String getUserMessage()                      { return userMessage; }
    public void setUserMessage(String userMessage)      { this.userMessage = userMessage; }

    public String getAiResponse()                       { return aiResponse; }
    public void setAiResponse(String aiResponse)        { this.aiResponse = aiResponse; }

    public String getModelUsed()                        { return modelUsed; }
    public void setModelUsed(String modelUsed)          { this.modelUsed = modelUsed; }

    public LocalDateTime getCreatedAt()                 { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)   { this.createdAt = createdAt; }
}
