package com.flexfit.service.impl;

import com.flexfit.dto.ProgressRecordRequest;
import com.flexfit.dto.ProgressRecordResponse;
import com.flexfit.dto.ProgressSummaryResponse;
import com.flexfit.entity.MemberProfile;
import com.flexfit.entity.ProgressRecord;
import com.flexfit.entity.User;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.repository.MemberProfileRepository;
import com.flexfit.repository.ProgressRecordRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.service.FitnessCalculationService;
import com.flexfit.service.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {

    private final ProgressRecordRepository progressRecordRepository;
    private final MemberProfileRepository memberProfileRepository;
    private final UserRepository userRepository;
    private final FitnessCalculationService fitnessCalculationService;

    @Override
    @Transactional
    public ProgressRecordResponse recordProgress(String memberEmail, ProgressRecordRequest request) {
        User member = userRepository.findByEmail(memberEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));

        MemberProfile profile = memberProfileRepository.findByUserId(member.getId()).orElse(null);
        Double bmi = null;
        if (profile != null && profile.getHeight() != null) {
            bmi = fitnessCalculationService.calculateBmi(request.getWeight(), profile.getHeight()).getBmi();
            profile.setWeight(request.getWeight());
            profile.setBmi(bmi);
            memberProfileRepository.save(profile);
        }

        ProgressRecord record = ProgressRecord.builder()
                .member(member)
                .recordedDate(request.getRecordedDate() != null ? request.getRecordedDate() : LocalDate.now())
                .weight(request.getWeight())
                .bmi(bmi)
                .notes(request.getNotes())
                .build();

        return toResponse(progressRecordRepository.save(record));
    }

    @Override
    @Transactional(readOnly = true)
    public ProgressSummaryResponse getMyProgress(String memberEmail) {
        User member = userRepository.findByEmail(memberEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        return buildSummary(member.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public ProgressSummaryResponse getMemberProgress(Long memberId) {
        if (!userRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        return buildSummary(memberId);
    }

    private ProgressSummaryResponse buildSummary(Long memberId) {
        List<ProgressRecord> records = progressRecordRepository.findByMemberIdOrderByRecordedDateDesc(memberId);
        List<ProgressRecordResponse> history = records.stream().map(this::toResponse).toList();

        Double currentWeight = records.isEmpty() ? null : records.get(0).getWeight();
        Double startingWeight = records.isEmpty() ? null : records.get(records.size() - 1).getWeight();
        Double weightChange = (currentWeight != null && startingWeight != null)
                ? Math.round((currentWeight - startingWeight) * 100.0) / 100.0 : null;
        Double currentBmi = records.isEmpty() ? null : records.get(0).getBmi();

        return ProgressSummaryResponse.builder()
                .startingWeight(startingWeight)
                .currentWeight(currentWeight)
                .weightChange(weightChange)
                .currentBmi(currentBmi)
                .history(history)
                .build();
    }

    private ProgressRecordResponse toResponse(ProgressRecord r) {
        return ProgressRecordResponse.builder()
                .id(r.getId())
                .memberId(r.getMember().getId())
                .recordedDate(r.getRecordedDate())
                .weight(r.getWeight())
                .bmi(r.getBmi())
                .notes(r.getNotes())
                .build();
    }
}
