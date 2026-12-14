CREATE DATABASE IF NOT EXISTS job_tracker;
USE job_tracker;

CREATE TABLE IF NOT EXISTS companies (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(100) NOT NULL UNIQUE,
    location  VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS applications (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    company_id    INT NOT NULL,
    role          VARCHAR(100) NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'APPLIED',
    applied_date  DATE NOT NULL,
    notes         VARCHAR(255),
    CONSTRAINT fk_app_company
        FOREIGN KEY (company_id) REFERENCES companies(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_status
        CHECK (status IN ('APPLIED', 'INTERVIEW', 'OFFER', 'REJECTED'))
);

INSERT INTO companies (name, location) VALUES
    ('Zoho', 'Chennai'),
    ('Freshworks', 'Chennai'),
    ('Infosys', 'Bengaluru');

INSERT INTO applications (company_id, role, status, applied_date, notes) VALUES
    (1, 'Java Developer', 'APPLIED',   '2026-11-20', 'Applied via careers page'),
    (2, 'Backend Intern', 'INTERVIEW', '2026-11-25', 'Round 1 cleared'),
    (3, 'Systems Engineer', 'REJECTED', '2026-11-10', NULL);
