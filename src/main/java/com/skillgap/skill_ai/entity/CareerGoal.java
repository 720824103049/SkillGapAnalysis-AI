
package com.skillgap.skill_ai.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "career_goals")
public class CareerGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Career name cannot be empty")
    @Column(nullable = false, unique = true)
    private String careerName;

    private String description;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private boolean custom = false;

    public CareerGoal() {
    }

    public CareerGoal(String careerName, String description) {
        this.careerName = careerName;
        this.description = description;
        this.category = "Other";
        this.custom = false;
    }

    public CareerGoal(String careerName, String description,
                      String category, boolean custom) {
        this.careerName = careerName;
        this.description = description;
        this.category = category;
        this.custom = custom;
    }

    public Long getId() {
        return id;
    }

    public String getCareerName() {
        return careerName;
    }

    public void setCareerName(String careerName) {
        this.careerName = careerName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isCustom() {
        return custom;
    }

    public void setCustom(boolean custom) {
        this.custom = custom;
    }
}
