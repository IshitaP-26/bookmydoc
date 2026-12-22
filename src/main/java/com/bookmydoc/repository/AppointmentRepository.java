package com.bookmydoc.repository;

import com.bookmydoc.entity.Appointment;
import com.bookmydoc.entity.AppointmentStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByDoctorIdAndAppointmentTimeAndStatus(
            Long doctorId, LocalDateTime appointmentTime, AppointmentStatus status);

    // Loads doctor and patient in the same query (avoids N+1 queries)
    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Appointment> findByPatientIdOrderByAppointmentTime(Long patientId);
}