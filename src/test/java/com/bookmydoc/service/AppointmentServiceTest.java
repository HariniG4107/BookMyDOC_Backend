package com.bookmydoc.service;

import com.bookmydoc.dto.AppointmentResponse;
import com.bookmydoc.dto.BookingRequest;
import com.bookmydoc.entity.Appointment;
import com.bookmydoc.entity.AppointmentStatus;
import com.bookmydoc.entity.Doctor;
import com.bookmydoc.entity.Patient;
import com.bookmydoc.exception.BadRequestException;
import com.bookmydoc.exception.ConflictException;
import com.bookmydoc.repository.AppointmentRepository;
import com.bookmydoc.repository.DoctorRepository;
import com.bookmydoc.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock AppointmentRepository appointments;
    @Mock DoctorRepository doctors;
    @Mock PatientRepository patients;
    @Mock Doctor doctor;
    @Mock Patient patient;

    AppointmentService service;

    @BeforeEach
    void setUp() {
        service = new AppointmentService(appointments, doctors, patients);
    }

    @Test
    void booksAppointmentSuccessfully() {
        LocalDateTime time = LocalDateTime.now().plusDays(5);
        when(doctor.getId()).thenReturn(1L);
        when(doctors.findById(1L)).thenReturn(Optional.of(doctor));
        when(patients.findById(2L)).thenReturn(Optional.of(patient));
        when(appointments.existsByDoctorIdAndAppointmentTimeAndStatus(
                1L, time, AppointmentStatus.BOOKED)).thenReturn(false);
        when(appointments.saveAndFlush(any(Appointment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        AppointmentResponse response = service.book(new BookingRequest(1L, 2L, time));

        assertEquals(AppointmentStatus.BOOKED, response.status());
        assertEquals(time, response.appointmentTime());
        verify(appointments).saveAndFlush(any(Appointment.class));
    }

    @Test
    void rejectsDoubleBookingWithConflict() {
        LocalDateTime time = LocalDateTime.now().plusDays(5);
        when(doctor.getId()).thenReturn(1L);
        when(doctors.findById(1L)).thenReturn(Optional.of(doctor));
        when(patients.findById(2L)).thenReturn(Optional.of(patient));
        when(appointments.existsByDoctorIdAndAppointmentTimeAndStatus(
                1L, time, AppointmentStatus.BOOKED)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.book(new BookingRequest(1L, 2L, time)));
        verify(appointments, never()).saveAndFlush(any());
    }

    @Test
    void rejectsBookingInThePast() {
        LocalDateTime past = LocalDateTime.now().minusDays(1);

        assertThrows(BadRequestException.class,
                () -> service.book(new BookingRequest(1L, 2L, past)));
        verifyNoInteractions(appointments);
    }

    @Test
    void concurrentBookingCaughtByDatabaseConstraintBecomesConflict() {
        LocalDateTime time = LocalDateTime.now().plusDays(5);
        when(doctor.getId()).thenReturn(1L);
        when(doctors.findById(1L)).thenReturn(Optional.of(doctor));
        when(patients.findById(2L)).thenReturn(Optional.of(patient));
        when(appointments.existsByDoctorIdAndAppointmentTimeAndStatus(
                1L, time, AppointmentStatus.BOOKED)).thenReturn(false);
        when(appointments.saveAndFlush(any(Appointment.class)))
                .thenThrow(new DataIntegrityViolationException("unique index violated"));

        assertThrows(ConflictException.class,
                () -> service.book(new BookingRequest(1L, 2L, time)));
    }
}