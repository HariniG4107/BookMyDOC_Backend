CREATE TABLE doctors (
                         id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         name VARCHAR(100) NOT NULL,
                         specialty VARCHAR(100) NOT NULL,
                         consultation_fee NUMERIC(10,2) NOT NULL CHECK (consultation_fee >= 0),
                         experience_years INTEGER NOT NULL CHECK (experience_years >= 0)
);

CREATE TABLE patients (
                          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          name VARCHAR(100) NOT NULL,
                          phone VARCHAR(20) NOT NULL,
                          email VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE appointments (
                              id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              doctor_id BIGINT NOT NULL REFERENCES doctors(id),
                              patient_id BIGINT NOT NULL REFERENCES patients(id),
                              appointment_time TIMESTAMP NOT NULL,
                              status VARCHAR(20) NOT NULL CHECK (status IN ('BOOKED', 'CANCELLED')),
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uk_doctor_booked_slot
    ON appointments (doctor_id, appointment_time)
    WHERE status = 'BOOKED';

CREATE INDEX idx_appointments_patient ON appointments (patient_id);