package com.flexfit.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "trainer_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
@ToString(exclude = "user")
public class TrainerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "fk_trainer_profile_user"))
    private User user;

    @Size(max = 150, message = "Specialization must not exceed 150 characters")
    @Column(length = 150)
    private String specialization;

    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experience; // in years

    @Size(max = 200, message = "Certification must not exceed 200 characters")
    @Column(length = 200)
    private String certification;

    @Column(columnDefinition = "TEXT")
    private String bio;
}
