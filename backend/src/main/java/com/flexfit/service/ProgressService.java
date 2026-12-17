package com.flexfit.service;

import com.flexfit.dto.ProgressRecordRequest;
import com.flexfit.dto.ProgressRecordResponse;
import com.flexfit.dto.ProgressSummaryResponse;

public interface ProgressService {
    ProgressRecordResponse recordProgress(String memberEmail, ProgressRecordRequest request);
    ProgressSummaryResponse getMyProgress(String memberEmail);
    ProgressSummaryResponse getMemberProgress(Long memberId);
}
