CREATE TABLE appointment
(
    id         BIGINT AUTO_INCREMENT NOT NULL,
    title      VARCHAR(255) NULL,
    date       datetime NULL,
    time       time NULL,
    patient_id BIGINT NULL,
    doctor_id  BIGINT NULL,
    CONSTRAINT pk_appointment PRIMARY KEY (id)
);

CREATE TABLE bill
(
    id          BIGINT AUTO_INCREMENT NOT NULL,
    amount DOUBLE NOT NULL,
    bill_status VARCHAR(255) NULL,
    CONSTRAINT pk_bill PRIMARY KEY (id)
);

CREATE TABLE doctor
(
    id         BIGINT AUTO_INCREMENT NOT NULL,
    name       VARCHAR(255) NULL,
    age        INT NOT NULL,
    phone_num  BIGINT NULL,
    gender     VARCHAR(255) NULL,
    speciality VARCHAR(255) NULL,
    CONSTRAINT pk_doctor PRIMARY KEY (id)
);

CREATE TABLE patient
(
    id        BIGINT AUTO_INCREMENT NOT NULL,
    name      VARCHAR(255) NULL,
    age       INT NOT NULL,
    phone_num BIGINT NULL,
    gender    VARCHAR(255) NULL,
    CONSTRAINT pk_patient PRIMARY KEY (id)
);

CREATE TABLE revchanges
(
    rev        BIGINT NOT NULL,
    entityname VARCHAR(255) NULL
);

CREATE TABLE revinfo
(
    rev      BIGINT NOT NULL,
    revtstmp BIGINT NULL,
    CONSTRAINT pk_revinfo PRIMARY KEY (rev)
);

ALTER TABLE appointment
    ADD CONSTRAINT FK_APPOINTMENT_ON_DOCTOR FOREIGN KEY (doctor_id) REFERENCES doctor (id);

ALTER TABLE appointment
    ADD CONSTRAINT FK_APPOINTMENT_ON_PATIENT FOREIGN KEY (patient_id) REFERENCES patient (id);

ALTER TABLE revchanges
    ADD CONSTRAINT fk_revchanges_on_default_tracking_modified_entities_changelog FOREIGN KEY (rev) REFERENCES revinfo (rev);