package com.bookmydoc.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.bookmydoc.dto.BookingRequest;
import com.bookmydoc.entity.*;
import com.bookmydoc.exception.*;
import com.bookmydoc.repository.*;
import java.time.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    private static final LocalDateTime SLOT = LocalDateTime.parse("2027-01-05T10:30:00");

    @Mock AppointmentRepository appointments;
    @Mock DoctorRepository doctors;
    @Mock PatientRepository patients;
    @Mock Doctor doctor;
    @Mock Patient patient;

    private AppointmentService service;

    @BeforeEach
    void setUp() {
        Clock fixed = Clock.fixed(Instant.parse("2027-01-01T00:00:00Z"), ZoneOffset.UTC);
        service = new AppointmentService(appointments, doctors, patients, fixed);
    }

    private void doctorAndPatientExist() {
        when(doctors.findById(1L)).thenReturn(Optional.of(doctor));
        when(patients.findById(2L)).thenReturn(Optional.of(patient));
        when(doctor.getId()).thenReturn(1L);
    }

    @Test
    void booksAFreeSlot() {
        doctorAndPatientExist();
        when(appointments.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));

        var response = service.book(new BookingRequest(1L, 2L, SLOT));

        assertEquals(AppointmentStatus.BOOKED, response.status());
        assertEquals(SLOT, response.appointmentTime());
    }

    @Test
    void rejectsATakenSlot() {
        doctorAndPatientExist();
        when(appointments.existsByDoctorIdAndAppointmentTimeAndStatus(1L, SLOT, AppointmentStatus.BOOKED))
                .thenReturn(true);

        assertThrows(ConflictException.class, () -> service.book(new BookingRequest(1L, 2L, SLOT)));
        verify(appointments, never()).saveAndFlush(any());
    }

    @Test
    void reportsConflictWhenAnotherRequestWinsTheRace() {
        doctorAndPatientExist();
        when(appointments.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException(
                "duplicate key violates " + AppointmentService.SLOT_INDEX));

        assertThrows(ConflictException.class, () -> service.book(new BookingRequest(1L, 2L, SLOT)));
    }

    @Test
    void rejectsATimeInThePast() {
        var request = new BookingRequest(1L, 2L, LocalDateTime.parse("2020-01-01T10:00:00"));

        assertThrows(BadRequestException.class, () -> service.book(request));
        verifyNoInteractions(appointments);
    }

    @Test
    void rejectsATimeBetweenSlots() {
        var request = new BookingRequest(1L, 2L, SLOT.plusMinutes(1));

        assertThrows(BadRequestException.class, () -> service.book(request));
    }
}