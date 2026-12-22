package com.bookmydoc.controller;

import com.bookmydoc.dto.DoctorResponse;
import com.bookmydoc.service.DoctorService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorService service;

    public DoctorController(DoctorService service) {
        this.service = service;
    }

    @GetMapping
    public List<DoctorResponse> list(@RequestParam(required = false) String specialty) {
        return service.list(specialty);
    }

    @GetMapping("/{id}")
    public DoctorResponse get(@PathVariable Long id) {
        return service.get(id);
    }
}