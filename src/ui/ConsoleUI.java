package ui;

import service.IncidentManager;
import service.IncidentPriorityCalculator;
import service.RescueTeamManager;
import service.TeamMatchingService;
import util.ReportGenerator;

import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner;

    private final IncidentManager incidentManager;
    private final RescueTeamManager rescueTeamManager;
    private final IncidentPriorityCalculator priorityCalculator;
    private final TeamMatchingService teamMatchingService;
    private final ReportGenerator reportGenerator;

    public ConsoleUI(
            IncidentManager incidentManager,
            RescueTeamManager rescueTeamManager,
            IncidentPriorityCalculator priorityCalculator,
            TeamMatchingService teamMatchingService,
            ReportGenerator reportGenerator) {

        this.scanner = new Scanner(System.in);
        this.incidentManager = incidentManager;
        this.rescueTeamManager = rescueTeamManager;
        this.priorityCalculator = priorityCalculator;
        this.teamMatchingService = teamMatchingService;
        this.reportGenerator = reportGenerator;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n======================================");
            System.out.println(" URBAN WILDLIFE RESCUE SYSTEM");
            System.out.println("======================================");
            System.out.println("1. Reporter");
            System.out.println("2. Rescue Coordinator");
            System.out.println("3. Rescue Team Member");
            System.out.println("4. Exit");
            System.out.println("======================================");

            System.out.print("Select your role: ");

            int choice = readChoice();

            switch (choice) {
                case 1:
                    displayReporterMenu();
                    break;

                case 2:
                    displayCoordinatorMenu();
                    break;

                case 3:
                    displayRescueTeamMemberMenu();
                    break;

                case 4:
                    running = false;
                    System.out.println("Thank you for using the system.");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // role - reporter
    private void displayReporterMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n========== REPORTER MENU ==========");
            System.out.println("1. Report a Wildlife Incident");
            System.out.println("2. View Reported Incidents");
            System.out.println("3. Back to Main Menu");
            System.out.println("===================================");

            System.out.print("Enter your choice: ");

            int choice = readChoice();

            switch (choice) {

                case 1:
                    System.out.println("Incident reporting will be implemented.");
                    break;

                case 2:
                    System.out.println("Viewing incidents will be implemented.");
                    break;

                case 3:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // Role - Rescue Coordinator
    private void displayCoordinatorMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n======= RESCUE COORDINATOR MENU =======");
            System.out.println("1. View All Incidents");
            System.out.println("2. Search for an Incident");
            System.out.println("3. Assess Incident Priority");
            System.out.println("4. Register Rescue Team");
            System.out.println("5. Find Suitable Rescue Teams");
            System.out.println("6. Assign Rescue Team");
            System.out.println("7. Update Incident Status");
            System.out.println("8. Generate Rescue Reports");
            System.out.println("9. Back to Main Menu");
            System.out.println("======================================");

            System.out.print("Enter your choice: ");

            int choice = readChoice();

            switch (choice) {

                case 1:
                    System.out.println("Viewing incidents will be implemented.");
                    break;

                case 2:
                    System.out.println("Incident searching will be implemented.");
                    break;

                case 3:
                    System.out.println("Priority assessment will be implemented.");
                    break;

                case 4:
                    System.out.println("Team registration will be implemented.");
                    break;

                case 5:
                    System.out.println("Team matching will be implemented.");
                    break;

                case 6:
                    System.out.println("Team assignment will be implemented.");
                    break;

                case 7:
                    System.out.println("Status updating will be implemented.");
                    break;

                case 8:
                    System.out.println("Report generation will be implemented.");
                    break;

                case 9:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // Role - Rescue Team Member
    private void displayRescueTeamMemberMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n======= RESCUE TEAM MEMBER MENU =======");
            System.out.println("1. View Assigned Incidents");
            System.out.println("2. View Incident Details");
            System.out.println("3. Update Rescue Status");
            System.out.println("4. Back to Main Menu");
            System.out.println("=======================================");

            System.out.print("Enter your choice: ");

            int choice = readChoice();

            switch (choice) {

                case 1:
                    System.out.println("Assigned incidents will be displayed here.");
                    break;

                case 2:
                    System.out.println("Incident details will be displayed here.");
                    break;

                case 3:
                    System.out.println("Rescue status updating will be implemented.");
                    break;

                case 4:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    //validates a menu choice
    private int readChoice() {
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            return choice;

        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
