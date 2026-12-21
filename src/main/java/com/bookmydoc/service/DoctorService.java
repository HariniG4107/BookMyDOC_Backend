package com.bookmydoc.service;

import com.bookmydoc.dto.DoctorResponse;
import com.bookmydoc.exception.NotFoundException;
import com.bookmydoc.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository repository;

    public DoctorService(DoctorRepository repository) { this.repository = repository; }

    public List<DoctorResponse> list(String specialty) {
        var doctors = (specialty == null || specialty.isBlank())
                ? repository.findAll()
                : repository.findBySpecialtyIgnoreCase(specialty);
        return doctors.stream().map(DoctorResponse::from).toList();
    }

    public DoctorResponse get(Long id) {
        return repository.findById(id).map(DoctorResponse::from)
                .orElseThrow(() -> new NotFoundException("Doctor not found with id " + id));
    }
}