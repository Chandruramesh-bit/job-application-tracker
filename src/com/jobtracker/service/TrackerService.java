package com.jobtracker.service;

import com.jobtracker.dao.ApplicationDAO;
import com.jobtracker.dao.CompanyDAO;
import com.jobtracker.exception.DatabaseException;
import com.jobtracker.exception.InvalidInputException;
import com.jobtracker.model.Company;
import com.jobtracker.model.JobApplication;
import com.jobtracker.model.Status;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TrackerService {
    private final CompanyDAO companyDAO = new CompanyDAO();
    private final ApplicationDAO applicationDAO = new ApplicationDAO();

    public int addApplication(String companyName, String location, String role,
                              String statusInput, String dateInput, String notes)
            throws DatabaseException {
        if (companyName == null || companyName.isBlank()) {
            throw new InvalidInputException("Company name cannot be empty.");
        }
        if (role == null || role.isBlank()) {
            throw new InvalidInputException("Role cannot be empty.");
        }
        Status status = statusInput == null || statusInput.isBlank()
                ? Status.APPLIED
                : Status.fromString(statusInput);
        LocalDate date = parseDate(dateInput);

        Company company = companyDAO.findByName(companyName.trim());
        if (company == null) {
            company = new Company(companyName.trim(), blankToNull(location));
            companyDAO.add(company);
        }

        JobApplication app = new JobApplication(
                company.getId(), role.trim(), status, date, blankToNull(notes));
        return applicationDAO.add(app);
    }

    public List<JobApplication> getAllApplications() throws DatabaseException {
        return applicationDAO.getAll();
    }

    public List<JobApplication> filterByStatusInDb(String statusInput) throws DatabaseException {
        return applicationDAO.getByStatus(Status.fromString(statusInput));
    }

    public List<JobApplication> searchByCompany(String keyword) throws DatabaseException {
        if (keyword == null || keyword.isBlank()) {
            throw new InvalidInputException("Search keyword cannot be empty.");
        }
        List<JobApplication> all = new ArrayList<>(applicationDAO.getAll());
        List<JobApplication> matches = new ArrayList<>();
        for (JobApplication app : all) {
            if (app.getCompanyName().toLowerCase().contains(keyword.trim().toLowerCase())) {
                matches.add(app);
            }
        }
        return matches;
    }

    public void updateStatus(String idInput, String statusInput) throws DatabaseException {
        int id = parseId(idInput);
        Status status = Status.fromString(statusInput);
        if (!applicationDAO.updateStatus(id, status)) {
            throw new InvalidInputException("No application found with id " + id + ".");
        }
    }

    public void deleteApplication(String idInput) throws DatabaseException {
        int id = parseId(idInput);
        if (!applicationDAO.delete(id)) {
            throw new InvalidInputException("No application found with id " + id + ".");
        }
    }

    public Map<String, Integer> statusReport() throws DatabaseException {
        return applicationDAO.countByStatus();
    }

    public Map<String, Integer> companyReport() throws DatabaseException {
        return applicationDAO.countByCompany();
    }

    private int parseId(String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new InvalidInputException("Id must be a number.");
        }
    }

    private LocalDate parseDate(String input) {
        if (input == null || input.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(input.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Date must look like 2026-12-31.");
        }
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}