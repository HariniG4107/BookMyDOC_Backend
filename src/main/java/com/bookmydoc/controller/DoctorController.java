package com.bookmydoc.controller;

import com.bookmydoc.dto.DoctorResponse;
import com.bookmydoc.service.DoctorService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/doctors")
public class DoctorController {
    private final DoctorService service;

    public DoctorController(DoctorService service) { this.service = service; }

    @GetMapping
    public List<DoctorResponse> list(@RequestParam(name = "specialty", required = false) String specialty) {
        return service.list(specialty);
    }

    @GetMapping("/{id}")
    public DoctorResponse get(@PathVariable("id") Long id) {
        return service.get(id);
    }
}