package com.bookmydoc.service;

import com.bookmydoc.dto.AppointmentResponse;
import com.bookmydoc.dto.BookingRequest;
import com.bookmydoc.entity.*;
import com.bookmydoc.exception.*;
import com.bookmydoc.repository.*;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    static final String SLOT_INDEX = "uk_appointments_booked_slot";
    private static final String SLOT_TAKEN = "Doctor already has an appointment at this time";

    private final AppointmentRepository appointments;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final Clock clock;

    public AppointmentService(AppointmentRepository appointments, DoctorRepository doctors,
                              PatientRepository patients, Clock clock) {
        this.appointments = appointments;
        this.doctors = doctors;
        this.patients = patients;
        this.clock = clock;
    }

    @Transactional
    public AppointmentResponse book(BookingRequest request) {
        LocalDateTime time = request.appointmentTime();
        if (!time.isAfter(LocalDateTime.now(clock))) {
            throw new BadRequestException("Appointment time must be in the future");
        }
        if (time.getMinute() % 30 != 0 || time.getSecond() != 0 || time.getNano() != 0) {
            throw new BadRequestException("Appointment time must be on a 30-minute slot (:00 or :30)");
        }
        Doctor doctor = doctors.findById(request.doctorId())
                .orElseThrow(() -> new NotFoundException("Doctor not found: " + request.doctorId()));
        Patient patient = patients.findById(request.patientId())
                .orElseThrow(() -> new NotFoundException("Patient not found: " + request.patientId()));

        // Fast path for the normal case. It is NOT what makes booking safe:
        // two requests can both pass this check at the same moment.
        if (appointments.existsByDoctorIdAndAppointmentTimeAndStatus(
                doctor.getId(), time, AppointmentStatus.BOOKED)) {
            throw new ConflictException(SLOT_TAKEN);
        }

        try {
            // The unique index is the real guarantee. Flush now so a violation is thrown here.
            Appointment saved = appointments.saveAndFlush(
                    new Appointment(doctor, patient, time, clock.instant()));
            return AppointmentResponse.from(saved);
        } catch (DataIntegrityViolationException e) {
            String cause = e.getMostSpecificCause().getMessage();
            if (cause != null && cause.contains(SLOT_INDEX)) {
                throw new ConflictException(SLOT_TAKEN);
            }
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listForPatient(Long patientId) {
        if (!patients.existsById(patientId)) {
            throw new NotFoundException("Patient not found: " + patientId);
        }
        return appointments.findByPatientIdOrderByAppointmentTime(patientId).stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    /** Cancelling an already cancelled appointment changes nothing and still succeeds. */
    @Transactional
    public AppointmentResponse cancel(Long id) {
        Appointment appointment = appointments.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found: " + id));
        appointment.cancel(); // saved automatically when the transaction commits
        return AppointmentResponse.from(appointment);
    }
}