package com.flexfit.dto;

import com.flexfit.enums.MembershipStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembershipResponse {
    private Long id;
    private Long memberId;
    private String memberName;
    private String planName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal amount;
    private MembershipStatus status;
}
