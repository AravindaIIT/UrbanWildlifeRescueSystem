package ui;

import service.IncidentManager;
import service.IncidentPriorityCalculator;
import service.RescueTeamManager;
import service.TeamMatchingService;
import util.ReportGenerator;

import java.util.Scanner;

import model.Animal;
import model.AquaticAnimal;
import model.User;
import java.util.List;
import java.util.ArrayList;

public class ConsoleUI {

    private final Scanner scanner;

    private final DisplayHelper displayHelper;
    private final TableDisplay tableDisplay;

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
        this.displayHelper = new DisplayHelper();
        this.tableDisplay = new TableDisplay();
        this.incidentManager = incidentManager;
        this.rescueTeamManager = rescueTeamManager;
        this.priorityCalculator = priorityCalculator;
        this.teamMatchingService = teamMatchingService;
        this.reportGenerator = reportGenerator;
    }

    public void start() {

        boolean running = true;

        displayHelper.displayHeading("URBAN WILDLIFE RESCUE SYSTEM");

        System.out.println();
        System.out.println("  Wildlife Incident and Rescue Coordination");
        System.out.println();
        System.out.println("  Welcome!");
        System.out.println("  Coordinate incidents, manage rescue teams,");
        System.out.println("  and support wildlife rescue operations.");
        System.out.println();

        displayHelper.displaySeparator();

        System.out.println("  Press ENTER to continue...");
        scanner.nextLine();

        while (running) {

            displayHelper.displayHeading("MAIN MENU");

            System.out.println();
            System.out.println("  [1] Reporter");
            System.out.println("      Submit and track wildlife incidents.");
            System.out.println();

            System.out.println("  [2] Rescue Coordinator");
            System.out.println("      Manage incidents and rescue teams.");
            System.out.println();

            System.out.println("  [3] Rescue Team Member");
            System.out.println("      View and update rescue assignments.");
            System.out.println();

            System.out.println("  [4] Exit");
            System.out.println();

            displayHelper.displaySeparator();

            System.out.print("  Select an option: ");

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
                    displayHelper.displayMessage(
                            "\nThank you for using the system. Goodbye!"
                    );
                    break;

                default:
                    displayHelper.displayMessage("Invalid choice.");
                    waitForEnter();
            }
        }
    }

    // role - reporter
    private void displayReporterMenu() {
        boolean back = false;

        while (!back) {
            String[] options = {
                    "Report a Wildlife Incident",
                    "View Reported Incidents",
                    "Back to Main Menu"
            };

            displayMenu("REPORTER MENU", options);

            int choice = readChoice();

            switch (choice) {

                case 1:
                    reportNewIncident();
                    waitForEnter();
                    break;

                case 2:
                    System.out.println("\nViewing incidents will be implemented.");
                    waitForEnter();
                    break;

                case 3:
                    back = true;
                    break;

                default:
                    displayHelper.displayMessage("Invalid choice. Please try again.");
                    waitForEnter();
            }
        }
    }

    // Role - Rescue Coordinator
    private void displayCoordinatorMenu() {

        boolean back = false;

        while (!back) {

            String[] options = {
                    "View All Incidents",
                    "Search for an Incident",
                    "Assess Incident Priority",
                    "Register Rescue Team",
                    "Find Suitable Rescue Teams",
                    "Assign Rescue Team",
                    "Update Incident Status",
                    "Generate Rescue Reports",
                    "Back to Main Menu"
            };

            displayMenu("RESCUE COORDINATOR MENU", options);

            int choice = readChoice();

            switch (choice) {

                case 1:
                    System.out.println("\nViewing incidents will be implemented.");
                    break;

                case 2:
                    System.out.println("\nIncident searching will be implemented.");
                    break;

                case 3:
                    System.out.println("\nPriority assessment will be implemented.");
                    break;

                case 4:
                    System.out.println("\nTeam registration will be implemented.");
                    break;

                case 5:
                    System.out.println("\nTeam matching will be implemented.");
                    break;

                case 6:
                    System.out.println("\nTeam assignment will be implemented.");
                    break;

                case 7:
                    System.out.println("\nStatus updating will be implemented.");
                    break;

                case 8:
                    System.out.println("\nReport generation will be implemented.");
                    break;

                case 9:
                    back = true;
                    break;

                default:
                    displayHelper.displayMessage("Invalid choice. Please try again.");
            }

            if (choice >= 1 && choice <= 8) {
                waitForEnter();
            } else if (choice < 1 || choice > 9) {
                waitForEnter();
            }
        }
    }

    // Role - Rescue Team Member
    private void displayRescueTeamMemberMenu() {

        boolean back = false;

        while (!back) {

            String[] options = {
                    "View Assigned Incidents",
                    "View Incident Details",
                    "Update Rescue Status",
                    "Back to Main Menu"
            };

            displayMenu("RESCUE TEAM MEMBER MENU", options);

            int choice = readChoice();

            switch (choice) {

                case 1:
                    System.out.println("\nAssigned incidents will be displayed here.");
                    waitForEnter();
                    break;

                case 2:
                    System.out.println("\nIncident details will be displayed here.");
                    waitForEnter();
                    break;

                case 3:
                    System.out.println("\nRescue status updating will be implemented.");
                    waitForEnter();
                    break;

                case 4:
                    back = true;
                    break;

                default:
                    displayHelper.displayMessage("Invalid choice. Please try again.");
                    waitForEnter();
            }
        }
    }

    private void reportNewIncident() {

        System.out.println("\n========== REPORT NEW INCIDENT ==========");

        try {

            // Animal info
            System.out.println("\n--- Animal Information ---");

            System.out.print("Enter animal type (Bird/Mammal/Reptile/Aquatic Animal): ");
            String animalType = scanner.nextLine().trim();

            String animalCategory = "";

            if (animalType.equalsIgnoreCase("Aquatic Animal")
                    || animalType.equalsIgnoreCase("AquaticAnimal")) {

                System.out.print("Enter animal category (e.g. Fish, Amphibia, Unknown): ");
                animalCategory = scanner.nextLine().trim();
            }

            System.out.print("Enter animal condition: ");
            String condition = scanner.nextLine().trim();

            System.out.print("Enter number of animals: ");
            String numberOfAnimals = scanner.nextLine().trim();


            // Incident info
            System.out.println("\n--- Incident Information ---");

            System.out.print("Enter incident location: ");
            String location = scanner.nextLine().trim();

            System.out.print("Is the animal in immediate danger? (Yes/No): ");
            String dangerInput = scanner.nextLine().trim();

            System.out.print("Enter special requirements (separate multiple items with |, or press Enter if none): ");
            String requirementsInput = scanner.nextLine().trim();


            // Reporter info
            System.out.println("\n--- Reporter Information ---");

            System.out.print("Enter your name: ");
            String reporterName = scanner.nextLine().trim();

            System.out.print("Enter your contact number: ");
            String reporterContact = scanner.nextLine().trim();


            // Validate animal info
            parser.Parser parser = new parser.Parser();

            model.Animal animal = parser.parseAnimal(
                    animalType,
                    animalCategory,
                    condition,
                    numberOfAnimals
            );


            // Validate immediate danger
            boolean immediateDanger;

            if (dangerInput.equalsIgnoreCase("Yes")) {
                immediateDanger = true;
            } else if (dangerInput.equalsIgnoreCase("No")) {
                immediateDanger = false;
            } else {
                throw new IllegalArgumentException(
                        "Please enter Yes or No for immediate danger."
                );
            }

            //Create reporter
            model.User reporter = new model.User(
                    reporterName,
                    reporterContact
            );

            // Generate incident ID
            String incidentId = incidentManager.generateIncidentId();

            // Convert special requirements into a list
            List<String> specialRequirements = new ArrayList<>(
                    new parser.Parser().parseList(requirementsInput)
            );

            // Create rescue incident
            model.RescueIncident incident = new model.RescueIncident(
                    incidentId,
                    animal,
                    location,
                    immediateDanger,
                    specialRequirements,
                    reporter,
                    null
            );

            // Save incident
            incidentManager.addIncident(incident);

            System.out.println("\nIncident successfully reported!");
            System.out.println("Incident ID: " + incidentId);
            System.out.println("The rescue coordination team can now review your incident.");

        } catch (IllegalArgumentException e) {

            System.out.println("\nInvalid incident information: " + e.getMessage());

        } catch (java.io.IOException e) {

            System.out.println("\nUnable to save the incident: " + e.getMessage());

        }
    }

    private void displayMenu(String heading, String[] options) {

        displayHelper.displayHeading(heading);

        System.out.println();

        for (int i = 0; i < options.length; i++) {

            System.out.println("  [" + (i + 1) + "] " + options[i]);
            System.out.println();
        }

        displayHelper.displaySeparator();

        System.out.print("  Select an option: ");
    }

    private void waitForEnter() {
        System.out.println("\nPress ENTER to try again...");
        scanner.nextLine();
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
