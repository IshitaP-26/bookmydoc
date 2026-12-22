# BookMyDOC Appointment Booking API

Java 17+, Spring Boot 3.5.16, PostgreSQL 17, Maven, Flyway.

## Run

Prerequisite: Docker.

```bash
cp .env.example .env          # then set DB_PASSWORD
docker compose up --build     # http://localhost:8080
```

Tests: `./mvnw test` (Windows: `.\mvnw.cmd test`). The concurrency test needs Docker.

## Schema

- doctors: id, name, specialty, consultation_fee, experience_years
- patients: id, name, phone (unique), email (unique)
- appointments: id, doctor_id, patient_id, appointment_time, status, created_at

## Preventing double booking

A partial unique index on (doctor_id, appointment_time) WHERE status = 'BOOKED'
lets PostgreSQL reject a second booking, even when two requests arrive together.
The service returns 409 Conflict. The earlier "is it taken?" check only handles
the common case. Cancelled appointments are not indexed, so the slot is freed.

## Endpoints

```bash
curl http://localhost:8080/doctors
curl "http://localhost:8080/doctors?specialty=cardiology"
curl http://localhost:8080/doctors/1
curl -X POST http://localhost:8080/appointments -H "Content-Type: application/json" \
  -d '{"doctorId":1,"patientId":2,"appointmentTime":"2027-01-05T10:30:00"}'
curl "http://localhost:8080/appointments?patientId=2"
curl -X DELETE http://localhost:8080/appointments/1
```

## Assumptions

- Slots are 30 minutes, starting at :00 or :30.
- Times are clinic local time (Asia/Kolkata).
- Cancelling twice returns 200 both times.
- Listing includes cancelled appointments.

## Not done

Authentication, doctor working hours, pagination, reports, API docs.

## Next steps

Add authentication first, then doctor working hours and an availability endpoint, then pagination.
