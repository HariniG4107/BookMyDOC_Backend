package com.bookmydoc.controller;

import com.bookmydoc.dto.AppointmentResponse;
import com.bookmydoc.dto.BookingRequest;
import com.bookmydoc.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {
    private final AppointmentService service;

    public AppointmentController(AppointmentService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<AppointmentResponse> book(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.book(request));
    }

    @GetMapping
    public List<AppointmentResponse> list(@RequestParam(name = "patientId") Long patientId) {
        return service.listForPatient(patientId);
    }

    @DeleteMapping("/{id}")
    public AppointmentResponse cancel(@PathVariable("id") Long id) {
        return service.cancel(id);
    }
}