package com.flexfit.service.impl;

import com.flexfit.dto.MembershipRequest;
import com.flexfit.dto.MembershipResponse;
import com.flexfit.entity.Membership;
import com.flexfit.entity.User;
import com.flexfit.enums.MembershipStatus;
import com.flexfit.repository.MembershipRepository;
import com.flexfit.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MembershipServiceImplTest {

    @Mock private MembershipRepository membershipRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private MembershipServiceImpl membershipService;

    @Test
    void createMembership_validRequest_returnsActiveMembership() {
        User member = User.builder().id(1L).fullName("Member").build();
        MembershipRequest req = MembershipRequest.builder()
                .memberId(1L)
                .planName("Pro Annual")
                .durationMonths(12)
                .amount(new BigDecimal("299.99"))
                .build();

        Membership saved = Membership.builder()
                .id(10L).member(member).planName("Pro Annual")
                .startDate(LocalDate.now()).endDate(LocalDate.now().plusMonths(12))
                .amount(new BigDecimal("299.99")).status(MembershipStatus.ACTIVE).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(member));
        when(membershipRepository.save(any(Membership.class))).thenReturn(saved);

        MembershipResponse res = membershipService.createMembership(req);
        assertEquals(MembershipStatus.ACTIVE, res.getStatus());
        assertEquals("Pro Annual", res.getPlanName());
    }

    @Test
    void renewMembership_addsMonthsAndSetsActive() {
        User member = User.builder().id(1L).fullName("Member").build();
        Membership existing = Membership.builder()
                .id(10L).member(member).planName("Monthly")
                .startDate(LocalDate.now().minusMonths(2))
                .endDate(LocalDate.now().minusDays(1))
                .amount(new BigDecimal("49.99"))
                .status(MembershipStatus.EXPIRED).build();

        when(membershipRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(membershipRepository.save(any(Membership.class))).thenAnswer(inv -> inv.getArgument(0));

        MembershipResponse res = membershipService.renewMembership(10L, 3);
        assertEquals(MembershipStatus.ACTIVE, res.getStatus());
        assertTrue(res.getEndDate().isAfter(LocalDate.now()));
    }
}
