package com.flexfit.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "exercises")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
@ToString(exclude = "workoutPlan")
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Exercise name is required")
    @Size(max = 120, message = "Exercise name must not exceed 120 characters")
    @Column(nullable = false, length = 120)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 80, message = "Muscle group must not exceed 80 characters")
    @Column(length = 80)
    private String muscleGroup;

    @Min(value = 1, message = "Sets must be at least 1")
    private Integer sets;

    @Min(value = 1, message = "Repetitions must be at least 1")
    private Integer repetitions;

    @Min(value = 1, message = "Duration must be at least 1 second")
    private Integer duration; // in seconds

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_plan_id", nullable = false, foreignKey = @ForeignKey(name = "fk_exercise_workout_plan"))
    private WorkoutPlan workoutPlan;
}
