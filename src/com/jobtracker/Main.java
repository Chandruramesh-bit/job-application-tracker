package com.jobtracker;

import com.jobtracker.exception.DatabaseException;
import com.jobtracker.exception.InvalidInputException;
import com.jobtracker.model.JobApplication;
import com.jobtracker.service.TrackerService;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final TrackerService service = new TrackerService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Job Application Tracker ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1": addApplication(); break;
                    case "2": showList(service.getAllApplications()); break;
                    case "3": filterByStatus(); break;
                    case "4": searchByCompany(); break;
                    case "5": updateStatus(); break;
                    case "6": deleteApplication(); break;
                    case "7": showReports(); break;
                    case "0": running = false; break;
                    default: System.out.println("Please choose a number from the menu.");
                }
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (DatabaseException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye, and good luck with the applications!");
    }

    private static void printMenu() {
        System.out.println("\n1. Add application");
        System.out.println("2. View all applications");
        System.out.println("3. Filter by status (SQL WHERE)");
        System.out.println("4. Search by company (ArrayList)");
        System.out.println("5. Update status");
        System.out.println("6. Delete application");
        System.out.println("7. Reports");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private static void addApplication() throws DatabaseException {
        String company = ask("Company name: ");
        String location = ask("Company location (optional): ");
        String role = ask("Role: ");
        String status = ask("Status [APPLIED/INTERVIEW/OFFER/REJECTED] (blank = APPLIED): ");
        String date = ask("Applied date yyyy-MM-dd (blank = today): ");
        String notes = ask("Notes (optional): ");
        int id = service.addApplication(company, location, role, status, date, notes);
        System.out.println("Saved! Application id = " + id);
    }

    private static void filterByStatus() throws DatabaseException {
        String status = ask("Status to show [APPLIED/INTERVIEW/OFFER/REJECTED]: ");
        showList(service.filterByStatusInDb(status));
    }

    private static void searchByCompany() throws DatabaseException {
        String keyword = ask("Company name contains: ");
        showList(service.searchByCompany(keyword));
    }

    private static void updateStatus() throws DatabaseException {
        String id = ask("Application id: ");
        String status = ask("New status [APPLIED/INTERVIEW/OFFER/REJECTED]: ");
        service.updateStatus(id, status);
        System.out.println("Status updated.");
    }

    private static void deleteApplication() throws DatabaseException {
        String id = ask("Application id to delete: ");
        String confirm = ask("Are you sure? (y/n): ");
        if (confirm.trim().equalsIgnoreCase("y")) {
            service.deleteApplication(id);
            System.out.println("Deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private static void showReports() throws DatabaseException {
        System.out.println("\n-- Applications by status --");
        for (Map.Entry<String, Integer> e : service.statusReport().entrySet()) {
            System.out.printf("%-12s %d%n", e.getKey(), e.getValue());
        }
        System.out.println("\n-- Applications by company --");
        for (Map.Entry<String, Integer> e : service.companyReport().entrySet()) {
            System.out.printf("%-20s %d%n", e.getKey(), e.getValue());
        }
    }

    private static void showList(List<JobApplication> list) {
        if (list.isEmpty()) {
            System.out.println("No applications found.");
            return;
        }
        System.out.printf("%-4s %-18s %-22s %-10s %-12s %s%n",
                "ID", "COMPANY", "ROLE", "STATUS", "DATE", "NOTES");
        for (JobApplication app : list) {
            System.out.println(app);
        }
    }
}