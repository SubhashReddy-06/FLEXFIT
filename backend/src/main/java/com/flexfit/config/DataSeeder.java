package com.flexfit.config;

import com.flexfit.entity.*;
import com.flexfit.enums.*;
import com.flexfit.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final String DEMO_PASSWORD = "FlexFit@2026";

    private final UserRepository userRepository;
    private final MemberProfileRepository memberProfileRepository;
    private final TrainerProfileRepository trainerProfileRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final ExerciseRepository exerciseRepository;
    private final MemberWorkoutRepository memberWorkoutRepository;
    private final NutritionPlanRepository nutritionPlanRepository;
    private final NutritionLogRepository nutritionLogRepository;
    private final AttendanceRepository attendanceRepository;
    private final MembershipRepository membershipRepository;
    private final ProgressRecordRepository progressRecordRepository;
    private final TrainerFeedbackRepository trainerFeedbackRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Skipping DataSeeder.");
            return;
        }

        String encodedPassword = passwordEncoder.encode(DEMO_PASSWORD);

        // 1. Admin
        User admin = userRepository.save(User.builder()
                .fullName("FlexFit Admin")
                .email("admin@flexfit.com")
                .password(encodedPassword)
                .role(Role.ADMIN)
                .phoneNumber("+1-555-0100")
                .active(true)
                .build());

        // 2. Trainers (3)
        List<User> trainers = new ArrayList<>();
        String[] trainerNames = {"Alex Rivera", "Maya Lin", "Marcus Vance"};
        String[] trainerEmails = {"trainer@flexfit.com", "maya.trainer@flexfit.com", "marcus.trainer@flexfit.com"};
        String[] specs = {"Strength & Conditioning", "HIIT & Fat Loss", "Mobility & Endurance"};

        for (int i = 0; i < 3; i++) {
            User t = userRepository.save(User.builder()
                    .fullName(trainerNames[i])
                    .email(trainerEmails[i])
                    .password(encodedPassword)
                    .role(Role.TRAINER)
                    .phoneNumber("+1-555-020" + i)
                    .active(true)
                    .build());
            trainerProfileRepository.save(TrainerProfile.builder()
                    .user(t)
                    .specialization(specs[i])
                    .experience(4 + i)
                    .certification("NASM-CPT")
                    .bio("Certified fitness coach specializing in " + specs[i])
                    .build());
            trainers.add(t);
        }

        // 3. Members (10)
        List<User> members = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            String email = (i == 1) ? "member@flexfit.com" : "member" + i + "@flexfit.com";
            User m = userRepository.save(User.builder()
                    .fullName("Demo Member " + i)
                    .email(email)
                    .password(encodedPassword)
                    .role(Role.MEMBER)
                    .phoneNumber("+1-555-030" + i)
                    .active(true)
                    .build());

            double weight = 65.0 + i * 2.0;
            double height = 165.0 + i;
            double bmi = Math.round((weight / Math.pow(height / 100.0, 2)) * 100.0) / 100.0;

            memberProfileRepository.save(MemberProfile.builder()
                    .user(m)
                    .age(22 + i)
                    .gender(i % 2 == 0 ? Gender.FEMALE : Gender.MALE)
                    .height(height)
                    .weight(weight)
                    .fitnessGoal(i % 2 == 0 ? FitnessGoal.WEIGHT_LOSS : FitnessGoal.MUSCLE_GAIN)
                    .activityLevel(ActivityLevel.MODERATELY_ACTIVE)
                    .bmi(bmi)
                    .dailyCalorieTarget(2100 + i * 50)
                    .build());
            members.add(m);
        }

        // 4. Workout Plans & Exercises
        WorkoutPlan strengthPlan = workoutPlanRepository.save(WorkoutPlan.builder()
                .title("Full Body Strength Foundation")
                .description("4-week compound strength program")
                .difficulty(DifficultyLevel.INTERMEDIATE)
                .duration(60)
                .trainer(trainers.get(0))
                .build());

        WorkoutPlan hiitPlan = workoutPlanRepository.save(WorkoutPlan.builder()
                .title("30-Min HIIT Fat Burn")
                .description("High-intensity interval conditioning")
                .difficulty(DifficultyLevel.BEGINNER)
                .duration(30)
                .trainer(trainers.get(1))
                .build());

        exerciseRepository.saveAll(List.of(
                Exercise.builder().name("Barbell Squat").muscleGroup("Legs").sets(4).repetitions(8).workoutPlan(strengthPlan).build(),
                Exercise.builder().name("Bench Press").muscleGroup("Chest").sets(4).repetitions(8).workoutPlan(strengthPlan).build(),
                Exercise.builder().name("Burpees").muscleGroup("Full Body").sets(3).repetitions(15).duration(45).workoutPlan(hiitPlan).build(),
                Exercise.builder().name("Mountain Climbers").muscleGroup("Core").sets(3).repetitions(20).duration(45).workoutPlan(hiitPlan).build()
        ));

        // 5. Assignments, Nutrition, Attendance, Memberships, Progress, Feedback
        for (int i = 0; i < members.size(); i++) {
            User m = members.get(i);
            User t = trainers.get(i % trainers.size());

            memberWorkoutRepository.save(MemberWorkout.builder()
                    .member(m)
                    .workoutPlan(i % 2 == 0 ? strengthPlan : hiitPlan)
                    .assignedDate(LocalDate.now().minusDays(3))
                    .status(i % 3 == 0 ? WorkoutStatus.COMPLETED : WorkoutStatus.IN_PROGRESS)
                    .completionPercentage(i % 3 == 0 ? 100 : 50)
                    .build());

            nutritionPlanRepository.save(NutritionPlan.builder()
                    .title("Balanced Macro Plan")
                    .description("High-protein daily nutrition target")
                    .dailyCalories(2200)
                    .protein(160.0)
                    .carbohydrates(220.0)
                    .fats(70.0)
                    .member(m)
                    .trainer(t)
                    .build());

            nutritionLogRepository.save(NutritionLog.builder()
                    .member(m)
                    .logDate(LocalDate.now())
                    .mealName("Grilled Chicken & Quinoa")
                    .calories(650)
                    .protein(48.0)
                    .carbohydrates(60.0)
                    .fats(18.0)
                    .build());

            attendanceRepository.save(Attendance.builder()
                    .member(m)
                    .attendanceDate(LocalDate.now().minusDays(1))
                    .checkInTime(LocalTime.of(8, 30))
                    .status(AttendanceStatus.PRESENT)
                    .build());

            membershipRepository.save(Membership.builder()
                    .member(m)
                    .planName(i % 2 == 0 ? "Pro Annual" : "Standard Monthly")
                    .startDate(LocalDate.now().minusMonths(1))
                    .endDate(i == 9 ? LocalDate.now().minusDays(2) : LocalDate.now().plusMonths(5))
                    .amount(i % 2 == 0 ? new BigDecimal("299.99") : new BigDecimal("49.99"))
                    .status(i == 9 ? MembershipStatus.EXPIRED : MembershipStatus.ACTIVE)
                    .build());

            progressRecordRepository.save(ProgressRecord.builder()
                    .member(m)
                    .recordedDate(LocalDate.now().minusDays(7))
                    .weight(68.0 + i * 2.0)
                    .bmi(23.5)
                    .notes("Baseline check-in")
                    .build());

            trainerFeedbackRepository.save(TrainerFeedback.builder()
                    .trainer(t)
                    .member(m)
                    .rating(5)
                    .comments("Great consistency and form!")
                    .build());
        }

        log.info("FlexFit demo data seeded successfully (Admin: {}, Trainers: {}, Members: {}).",
                admin.getEmail(), trainers.size(), members.size());
    }
}
