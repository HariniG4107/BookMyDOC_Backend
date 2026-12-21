package com.bookmydoc.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "doctors")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String specialty;
    private BigDecimal consultationFee;
    private Integer experienceYears;

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    public Integer getExperienceYears() { return experienceYears; }
}