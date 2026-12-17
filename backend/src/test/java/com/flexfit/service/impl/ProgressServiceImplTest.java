package com.flexfit.service.impl;

import com.flexfit.dto.ProgressSummaryResponse;
import com.flexfit.entity.ProgressRecord;
import com.flexfit.entity.User;
import com.flexfit.repository.MemberProfileRepository;
import com.flexfit.repository.ProgressRecordRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.service.FitnessCalculationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgressServiceImplTest {

    @Mock private ProgressRecordRepository progressRecordRepository;
    @Mock private MemberProfileRepository memberProfileRepository;
    @Mock private UserRepository userRepository;
    @Mock private FitnessCalculationService fitnessCalculationService;

    @InjectMocks
    private ProgressServiceImpl progressService;

    @Test
    void getMyProgress_multipleRecords_calculatesWeightChange() {
        User member = User.builder().id(1L).email("m@flexfit.com").build();
        ProgressRecord latest = ProgressRecord.builder().id(2L).member(member).recordedDate(LocalDate.now()).weight(72.5).bmi(23.7).build();
        ProgressRecord oldest = ProgressRecord.builder().id(1L).member(member).recordedDate(LocalDate.now().minusDays(30)).weight(75.0).bmi(24.5).build();

        when(userRepository.findByEmail("m@flexfit.com")).thenReturn(Optional.of(member));
        when(progressRecordRepository.findByMemberIdOrderByRecordedDateDesc(1L)).thenReturn(List.of(latest, oldest));

        ProgressSummaryResponse summary = progressService.getMyProgress("m@flexfit.com");
        assertEquals(75.0, summary.getStartingWeight());
        assertEquals(72.5, summary.getCurrentWeight());
        assertEquals(-2.5, summary.getWeightChange());
        assertEquals(2, summary.getHistory().size());
    }
}
