package com.bookmydoc.repository;

import com.bookmydoc.entity.Appointment;
import com.bookmydoc.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByDoctorIdAndAppointmentTimeAndStatus(Long doctorId, LocalDateTime time, AppointmentStatus status);
    List<Appointment> findByPatientIdOrderByAppointmentTimeAsc(Long patientId);
}