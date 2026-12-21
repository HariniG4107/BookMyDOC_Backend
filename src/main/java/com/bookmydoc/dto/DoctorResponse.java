package com.bookmydoc.dto;

import com.bookmydoc.entity.Doctor;
import java.math.BigDecimal;

public record DoctorResponse(Long id, String name, String specialty,
                             BigDecimal consultationFee, Integer experienceYears) {
    public static DoctorResponse from(Doctor d) {
        return new DoctorResponse(d.getId(), d.getName(), d.getSpecialty(),
                d.getConsultationFee(), d.getExperienceYears());
    }
}