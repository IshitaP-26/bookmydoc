package com.bookmydoc.service;

import com.bookmydoc.dto.DoctorResponse;
import com.bookmydoc.entity.Doctor;
import com.bookmydoc.exception.NotFoundException;
import com.bookmydoc.repository.DoctorRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class DoctorService {

    private final DoctorRepository doctors;

    public DoctorService(DoctorRepository doctors) {
        this.doctors = doctors;
    }

    public List<DoctorResponse> list(String specialty) {
        Sort byId = Sort.by("id");
        List<Doctor> result = specialty == null || specialty.isBlank()
                ? doctors.findAll(byId)
                : doctors.findBySpecialtyIgnoreCase(specialty.trim(), byId);
        return result.stream().map(DoctorResponse::from).toList();
    }

    public DoctorResponse get(Long id) {
        return doctors.findById(id)
                .map(DoctorResponse::from)
                .orElseThrow(() -> new NotFoundException("Doctor not found: " + id));
    }
}