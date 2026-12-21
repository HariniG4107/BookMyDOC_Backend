package com.bookmydoc.service;

import com.bookmydoc.dto.AppointmentResponse;
import com.bookmydoc.dto.BookingRequest;
import com.bookmydoc.entity.Appointment;
import com.bookmydoc.entity.AppointmentStatus;
import com.bookmydoc.entity.Doctor;
import com.bookmydoc.entity.Patient;
import com.bookmydoc.exception.BadRequestException;
import com.bookmydoc.exception.ConflictException;
import com.bookmydoc.exception.NotFoundException;
import com.bookmydoc.repository.AppointmentRepository;
import com.bookmydoc.repository.DoctorRepository;
import com.bookmydoc.repository.PatientRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final DoctorRepository doctors;
    private final PatientRepository patients;

    public AppointmentService(AppointmentRepository appointments, DoctorRepository doctors,
                              PatientRepository patients) {
        this.appointments = appointments;
        this.doctors = doctors;
        this.patients = patients;
    }

    @Transactional
    public AppointmentResponse book(BookingRequest request) {
        if (!request.appointmentTime().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Appointment time must be in the future");
        }
        Doctor doctor = doctors.findById(request.doctorId())
                .orElseThrow(() -> new NotFoundException("Doctor not found with id " + request.doctorId()));
        Patient patient = patients.findById(request.patientId())
                .orElseThrow(() -> new NotFoundException("Patient not found with id " + request.patientId()));

        // Friendly early check
        if (appointments.existsByDoctorIdAndAppointmentTimeAndStatus(
                doctor.getId(), request.appointmentTime(), AppointmentStatus.BOOKED)) {
            throw new ConflictException("Doctor already has an appointment at this time");
        }
        // The database unique index is the real protection against simultaneous requests
        try {
            Appointment saved = appointments.saveAndFlush(
                    new Appointment(doctor, patient, request.appointmentTime()));
            return AppointmentResponse.from(saved);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Doctor already has an appointment at this time");
        }
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listForPatient(Long patientId) {
        if (!patients.existsById(patientId)) {
            throw new NotFoundException("Patient not found with id " + patientId);
        }
        return appointments.findByPatientIdOrderByAppointmentTimeAsc(patientId)
                .stream().map(AppointmentResponse::from).toList();
    }

    @Transactional
    public AppointmentResponse cancel(Long id) {
        Appointment a = appointments.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found with id " + id));
        a.cancel();
        return AppointmentResponse.from(a);
    }
}