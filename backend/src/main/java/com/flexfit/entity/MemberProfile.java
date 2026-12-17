package com.flexfit.entity;

import com.flexfit.enums.ActivityLevel;
import com.flexfit.enums.FitnessGoal;
import com.flexfit.enums.Gender;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

@Entity
@Table(name = "member_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
@ToString(exclude = "user")
public class MemberProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "fk_member_profile_user"))
    private User user;

    @Min(value = 10, message = "Age must be at least 10")
    @Max(value = 120, message = "Age must not exceed 120")
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Gender gender;

    @DecimalMin(value = "50.0", message = "Height must be at least 50 cm")
    private Double height; // in cm

    @DecimalMin(value = "20.0", message = "Weight must be at least 20 kg")
    private Double weight; // in kg

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private FitnessGoal fitnessGoal;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ActivityLevel activityLevel;

    private Double bmi;

    @Min(value = 500, message = "Daily calorie target must be at least 500")
    private Integer dailyCalorieTarget;
}
