package com.bookmydoc.controller;

import com.bookmydoc.dto.AppointmentResponse;
import com.bookmydoc.dto.BookingRequest;
import com.bookmydoc.service.AppointmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@Valid @RequestBody BookingRequest request) {
        return service.book(request);
    }

    @GetMapping
    public List<AppointmentResponse> list(@RequestParam Long patientId) {
        return service.listForPatient(patientId);
    }

    @DeleteMapping("/{id}")
    public AppointmentResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }
}