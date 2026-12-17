package com.flexfit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembershipReportResponse {
    private long totalMemberships;
    private long activeMemberships;
    private long expiredMemberships;
    private long cancelledMemberships;
    private BigDecimal totalRecordedRevenue;
}
