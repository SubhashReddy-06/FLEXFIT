package com.flexfit.service.impl;

import com.flexfit.dto.AttendanceRequest;
import com.flexfit.dto.AttendanceResponse;
import com.flexfit.entity.Attendance;
import com.flexfit.entity.User;
import com.flexfit.enums.AttendanceStatus;
import com.flexfit.exception.DuplicateResourceException;
import com.flexfit.repository.AttendanceRepository;
import com.flexfit.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceImplTest {

    @Mock private AttendanceRepository attendanceRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    @Test
    void checkIn_newDate_recordsAttendance() {
        User member = User.builder().id(1L).fullName("Member").email("m@flexfit.com").build();
        LocalDate today = LocalDate.now();
        Attendance saved = Attendance.builder().id(10L).member(member).attendanceDate(today).status(AttendanceStatus.PRESENT).build();

        when(userRepository.findByEmail("m@flexfit.com")).thenReturn(Optional.of(member));
        when(attendanceRepository.findByMemberIdAndAttendanceDate(1L, today)).thenReturn(Optional.empty());
        when(attendanceRepository.save(any(Attendance.class))).thenReturn(saved);

        AttendanceResponse res = attendanceService.checkIn("m@flexfit.com", new AttendanceRequest(null, today, AttendanceStatus.PRESENT));
        assertEquals(AttendanceStatus.PRESENT, res.getStatus());
    }

    @Test
    void checkIn_duplicateDate_throwsDuplicateResource() {
        User member = User.builder().id(1L).email("m@flexfit.com").build();
        LocalDate today = LocalDate.now();

        when(userRepository.findByEmail("m@flexfit.com")).thenReturn(Optional.of(member));
        when(attendanceRepository.findByMemberIdAndAttendanceDate(1L, today))
                .thenReturn(Optional.of(new Attendance()));

        assertThrows(DuplicateResourceException.class,
                () -> attendanceService.checkIn("m@flexfit.com", new AttendanceRequest(null, today, null)));
    }
}
