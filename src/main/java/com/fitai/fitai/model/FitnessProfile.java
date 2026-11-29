package com.fitai.fitai.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name="fitness_profiles")
@Getter
@Setter
public class FitnessProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="user_id",nullable=false,unique = true)
    private User user;
    @Column (name="experience_level", length=255)
    private String experienceLevel;
    @Enumerated(EnumType.STRING)
    @Column(name="activity_level",length = 255)
    private ActivityLevel activityLevel;
    @Column(name="training_days")
    private Integer trainingDays;

    @Enumerated(EnumType.STRING)
    @Column(name="gender",length = 20)
    private Gender gender;
    @Column(name="age")
    private Integer age;
    @Column(name="height_cm")
    private Double heightCm;
    @Column(name="weight_kg")
    private Double weightKg;

    @Enumerated(EnumType.STRING)
    @Column(name="fitness_goal",length=255)
    private FitnessGoal fitnessGoal;
}
