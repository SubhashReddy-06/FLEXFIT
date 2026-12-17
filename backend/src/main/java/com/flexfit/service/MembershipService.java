package com.flexfit.service;

import com.flexfit.dto.MembershipReportResponse;
import com.flexfit.dto.MembershipRequest;
import com.flexfit.dto.MembershipResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MembershipService {
    MembershipResponse createMembership(MembershipRequest request);
    MembershipResponse renewMembership(Long membershipId, Integer durationMonths);
    MembershipResponse expireMembership(Long membershipId);
    List<MembershipResponse> getMyMemberships(String memberEmail);
    Page<MembershipResponse> getAllMemberships(Pageable pageable);
    MembershipReportResponse getMembershipReport();
}
