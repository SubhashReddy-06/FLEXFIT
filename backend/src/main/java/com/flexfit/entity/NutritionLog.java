package com.flexfit.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "nutrition_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
@ToString(exclude = "member")
public class NutritionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false, foreignKey = @ForeignKey(name = "fk_nutrition_log_member"))
    private User member;

    @NotNull(message = "Log date is required")
    @Column(nullable = false)
    private LocalDate logDate;

    @Column(length = 150)
    private String mealName;

    @NotNull(message = "Calories are required")
    @Min(value = 0, message = "Calories cannot be negative")
    @Column(nullable = false)
    private Integer calories;

    @Min(value = 0, message = "Protein cannot be negative")
    @Builder.Default
    private Double protein = 0.0;

    @Min(value = 0, message = "Carbohydrates cannot be negative")
    @Builder.Default
    private Double carbohydrates = 0.0;

    @Min(value = 0, message = "Fats cannot be negative")
    @Builder.Default
    private Double fats = 0.0;
}
