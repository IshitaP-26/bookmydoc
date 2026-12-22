CREATE TABLE doctors (
                         id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         name              VARCHAR(100)  NOT NULL,
                         specialty         VARCHAR(100)  NOT NULL,
                         consultation_fee  NUMERIC(10,2) NOT NULL CHECK (consultation_fee >= 0),
                         experience_years  INTEGER       NOT NULL CHECK (experience_years >= 0)
);

-- Supports the case-insensitive specialty filter
CREATE INDEX idx_doctors_specialty ON doctors (UPPER(specialty));

CREATE TABLE patients (
                          id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          name   VARCHAR(100) NOT NULL,
                          phone  VARCHAR(20)  NOT NULL UNIQUE,
                          email  VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE appointments (
                              id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              doctor_id         BIGINT      NOT NULL REFERENCES doctors (id),
                              patient_id        BIGINT      NOT NULL REFERENCES patients (id),
                              appointment_time  TIMESTAMP   NOT NULL,
                              status            VARCHAR(20) NOT NULL CHECK (status IN ('BOOKED', 'CANCELLED')),
                              created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- Slots are 30 minutes long and start at :00 or :30
                              CONSTRAINT chk_appointments_slot CHECK (
                                  EXTRACT(MINUTE FROM appointment_time) IN (0, 30)
                                      AND EXTRACT(SECOND FROM appointment_time) = 0)
);

-- The double-booking rule: at most one BOOKED row per doctor and time.
-- Cancelled rows are not in the index, so the slot becomes free again.
CREATE UNIQUE INDEX uk_appointments_booked_slot
    ON appointments (doctor_id, appointment_time)
    WHERE status = 'BOOKED';

CREATE INDEX idx_appointments_patient ON appointments (patient_id, appointment_time);