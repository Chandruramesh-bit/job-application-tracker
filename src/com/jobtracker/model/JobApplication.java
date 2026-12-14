package com.jobtracker.model;

import java.time.LocalDate;

public class JobApplication {
    private int id;
    private int companyId;
    private String companyName;
    private String role;
    private Status status;
    private LocalDate appliedDate;
    private String notes;

    public JobApplication(int id, int companyId, String companyName, String role,
                          Status status, LocalDate appliedDate, String notes) {
        this.id = id;
        this.companyId = companyId;
        this.companyName = companyName;
        this.role = role;
        this.status = status;
        this.appliedDate = appliedDate;
        this.notes = notes;
    }

    public JobApplication(int companyId, String role, Status status,
                          LocalDate appliedDate, String notes) {
        this(0, companyId, null, role, status, appliedDate, notes);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCompanyId() { return companyId; }
    public String getCompanyName() { return companyName; }
    public String getRole() { return role; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDate getAppliedDate() { return appliedDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return String.format("%-4d %-18s %-22s %-10s %-12s %s",
                id,
                companyName == null ? "#" + companyId : companyName,
                role, status, appliedDate,
                notes == null ? "" : notes);
    }
}