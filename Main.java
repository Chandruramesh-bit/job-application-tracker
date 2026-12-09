import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final ArrayList<Application> applications = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1:
                    addApplication();
                    break;
                case 2:
                    viewApplications();
                    break;
                case 3:
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1, 2 or 3.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Job Application Tracker ===");
        System.out.println("1. Add application");
        System.out.println("2. View all applications");
        System.out.println("3. Exit");
    }

    private static void addApplication() {
        System.out.print("Company: ");
        String company = scanner.nextLine().trim();
        System.out.print("Role: ");
        String role = scanner.nextLine().trim();

        if (company.isEmpty() || role.isEmpty()) {
            System.out.println("Company and role cannot be empty.");
            return;
        }

        String status = chooseStatus();
        applications.add(new Application(company, role, status));
        System.out.println("Application added.");
    }

    private static String chooseStatus() {
        while (true) {
            System.out.println("Status: 1. Applied  2. Interview  3. Rejected");
            int choice = readInt("Choose status: ");
            if (choice == 1) return "Applied";
            if (choice == 2) return "Interview";
            if (choice == 3) return "Rejected";
            System.out.println("Invalid status. Try again.");
        }
    }

    private static void viewApplications() {
        if (applications.isEmpty()) {
            System.out.println("No applications yet.");
            return;
        }
        for (int i = 0; i < applications.size(); i++) {
            System.out.println((i + 1) + ". " + applications.get(i));
        }
    }

    // Reads a number safely so typing letters does not crash the program
    private static int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
