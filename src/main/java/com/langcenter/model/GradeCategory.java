package com.langcenter.model;

import jakarta.persistence.*;

@Entity
@Table(name = "grade_categories")
public class GradeCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false)
    private int coefficient;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public GradeCategory() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCoefficient() { return coefficient; }
    public void setCoefficient(int coefficient) { this.coefficient = coefficient; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}