package ui;

import model.*;
import service.IncidentManager;
import service.IncidentPriorityCalculator;
import service.RescueTeamManager;
import service.TeamMatchingService;
import util.ReportGenerator;

import java.util.Scanner;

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
                    viewAllIncidents();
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
                    viewReportedIncidents();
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
                    searchIncident();
                    break;

                case 3:
                    assessIncidentPriority();
                    break;

                case 4:
                    registerRescueTeam();
                    waitForEnter();
                    break;

                case 5:
                    findSuitableRescueTeams();
                    waitForEnter();
                    break;

                case 6:
                    assignRescueTeam();
                    waitForEnter();
                    break;

                case 7:
                    updateIncidentStatus();
                    waitForEnter();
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

    // Displays incidents reports
    private void viewReportedIncidents() {

        System.out.println("\n========== VIEW REPORTED INCIDENTS ==========");

        System.out.print("Enter your contact number: ");
        String contactNumber = scanner.nextLine().trim();

        List<model.RescueIncident> reportedIncidents = new ArrayList<>();

        for (model.RescueIncident incident : incidentManager.getAllIncidents()) {

            if (incident.getReporter().getContactNumber()
                    .equalsIgnoreCase(contactNumber)) {

                reportedIncidents.add(incident);
            }
        }

        if (reportedIncidents.isEmpty()) {
            System.out.println("\nNo incidents found for this contact number.");
            return;
        }

        String[] headers = {
                "Incident ID",
                "Animal Type",
                "Location",
                "Priority",
                "Status"
        };

        List<String[]> rows = new ArrayList<>();

        for (model.RescueIncident incident : reportedIncidents) {

            String[] row = {
                    incident.getIncidentId(),
                    incident.getAnimal().getAnimalType(),
                    incident.getLocation(),
                    incident.getPriority().toString(),
                    incident.getStatus().toString()
            };

            rows.add(row);
        }

        System.out.println("\nYour Reported Incidents:");
        tableDisplay.displayTable(headers, rows);
    }

    private void viewAllIncidents() {

        System.out.println("\n========== ALL WILDLIFE INCIDENTS ==========");

        List<model.RescueIncident> incidents =
                incidentManager.getAllIncidents();

        if (incidents.isEmpty()) {
            System.out.println("\nNo incidents have been reported yet.");
            return;
        }

        String[] headers = {
                "Incident ID",
                "Animal Type",
                "Location",
                "Priority",
                "Status"
        };

        List<String[]> rows = new ArrayList<>();

        for (model.RescueIncident incident : incidents) {

            String[] row = {
                    incident.getIncidentId(),
                    incident.getAnimal().getAnimalType(),
                    incident.getLocation(),
                    incident.getPriority().toString(),
                    incident.getStatus().toString()
            };

            rows.add(row);
        }

        tableDisplay.displayTable(headers, rows);
    }

    // Searches for incident
    private void searchIncident() {
        System.out.println("\n========== SEARCH INCIDENT ==========");

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        model.RescueIncident incident =
                incidentManager.findIncidentById(incidentId);

        if (incident == null) {
            System.out.println("\nNo incident found with ID: " + incidentId);
            return;
        }
        System.out.println("\nIncident Details");
        displayHelper.displaySeparator();

        System.out.println("Incident ID       : " + incident.getIncidentId());
        System.out.println("Animal Type       : " + incident.getAnimal().getAnimalType());
        System.out.println("Animal Condition  : " + incident.getAnimal().getCondition());
        System.out.println("Number of Animals : " + incident.getAnimal().getNumberOfAnimals());
        System.out.println("Location          : " + incident.getLocation());
        System.out.println("Immediate Danger  : " + incident.isImmediateDanger());
        System.out.println("Priority          : " + incident.getPriority());
        System.out.println("Status            : " + incident.getStatus());
        System.out.println("Assigned Team     : " + incident.getAssignedTeamId());

        displayHelper.displaySeparator();
    }

    private void assessIncidentPriority() {
        System.out.println("\n========== ASSESS INCIDENT PRIORITY ==========");

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        try {
            model.IncidentPriority priority =
                    incidentManager.assessIncidentPriority(incidentId);
            System.out.println("\nIncident priority successfully assessed.");
            System.out.println("Incident ID : " + incidentId);
            System.out.println("Priority    : " + priority);

        } catch (IllegalArgumentException e) {
            System.out.println("\nUnable to assess priority: " + e.getMessage());

        } catch (java.io.IOException e) {
            System.out.println("\nUnable to save priority: " + e.getMessage());
        }
    }

    // Registers a new rescue team
    private void registerRescueTeam() {

        System.out.println("\n========== REGISTER RESCUE TEAM ==========");

        System.out.print("Enter Team ID: ");
        String teamId = scanner.nextLine().trim();

        System.out.print("Enter Team Name: ");
        String teamName = scanner.nextLine().trim();

        System.out.print("Enter Supported Animal Types (comma-separated): ");
        String animalTypesInput = scanner.nextLine();

        System.out.print("Enter Rescue Skills (comma-separated): ");
        String rescueSkillsInput = scanner.nextLine();

        System.out.print("Enter Available Equipment (comma-separated): ");
        String equipmentInput = scanner.nextLine();

        System.out.print("Enter Maximum Simultaneous Incidents: ");
        int maxIncidents;

        try {
            maxIncidents = Integer.parseInt(scanner.nextLine().trim());

            List<String> supportedAnimalTypes =
                    parseListInput(animalTypesInput);

            List<String> rescueSkills =
                    parseListInput(rescueSkillsInput);

            List<String> availableEquipment =
                    parseListInput(equipmentInput);

            RescueTeam team = new RescueTeam(
                    teamId,
                    teamName,
                    new ArrayList<RescueTeamMember>(),
                    supportedAnimalTypes,
                    rescueSkills,
                    availableEquipment,
                    maxIncidents
            );

            rescueTeamManager.addTeam(team);

            System.out.println("\nRescue team registered successfully.");
            System.out.println("Team ID   : " + team.getTeamId());
            System.out.println("Team Name : " + team.getTeamName());

        } catch (NumberFormatException e) {

            System.out.println("\nMaximum simultaneous incidents must be a valid number.");

        } catch (IllegalArgumentException e) {

            System.out.println("\nUnable to register team: " + e.getMessage());

        } catch (java.io.IOException e) {

            System.out.println("\nUnable to save rescue team: " + e.getMessage());
        }
    }


    private void findSuitableRescueTeams() {

        System.out.println("\n========== FIND SUITABLE RESCUE TEAMS ==========");

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        try {

            List<RescueTeam> suitableTeams =
                    incidentManager.findSuitableTeams(incidentId);

            if (suitableTeams.isEmpty()) {
                System.out.println("\nNo suitable rescue teams found for this incident.");
                return;
            }

            String[] headers = {
                    "Team ID",
                    "Team Name",
                    "Animal Types",
                    "Rescue Skills",
                    "Equipment",
                    "Status"
            };

            List<String[]> rows = new ArrayList<>();

            for (RescueTeam team : suitableTeams) {

                String[] row = {
                        team.getTeamId(),
                        team.getTeamName(),
                        String.join(", ", team.getSupportedAnimalTypes()),
                        String.join(", ", team.getRescueSkills()),
                        String.join(", ", team.getAvailableEquipment()),
                        team.getStatus().toString()
                };
                rows.add(row);
            }
            System.out.println("\nSuitable Rescue Teams:");
            tableDisplay.displayTable(headers, rows);

        } catch (IllegalArgumentException e) {

            System.out.println("\nUnable to find suitable teams: " + e.getMessage());

        } catch (IllegalStateException e) {

            System.out.println("\nSystem error: " + e.getMessage());
        }
    }

    private void assignRescueTeam() {

        System.out.println("\n========== ASSIGN RESCUE TEAM ==========");

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        try {

            List<RescueTeam> suitableTeams =
                    incidentManager.findSuitableTeams(incidentId);

            if (suitableTeams.isEmpty()) {
                System.out.println("\nNo suitable rescue teams are available.");
                return;
            }

            System.out.println("\nSuitable Rescue Teams:");

            String[] headers = {
                    "Team ID",
                    "Team Name",
                    "Status",
                    "Current Workload"
            };

            List<String[]> rows = new ArrayList<>();

            for (RescueTeam team : suitableTeams) {

                String[] row = {
                        team.getTeamId(),
                        team.getTeamName(),
                        team.getStatus().toString(),
                        String.valueOf(team.getCurrentWorkload())
                };
                rows.add(row);
            }

            tableDisplay.displayTable(headers, rows);

            System.out.print("\nEnter the Team ID to assign: ");
            String teamId = scanner.nextLine().trim();

            incidentManager.assignRescueTeam(incidentId, teamId);

            System.out.println("\nRescue team successfully assigned.");
            System.out.println("Incident ID : " + incidentId);
            System.out.println("Team ID     : " + teamId);

        } catch (IllegalArgumentException e) {
            System.out.println("\nUnable to assign rescue team: " + e.getMessage());

        } catch (IllegalStateException e){
            System.out.println("\nUnable to assign rescue team: " + e.getMessage());

        } catch (java.io.IOException e) {
            System.out.println("\nUnable to save assignment: " + e.getMessage());
        }
    }

    private void updateIncidentStatus() {

        System.out.println("\n========== UPDATE INCIDENT STATUS ==========");

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        model.RescueIncident incident =
                incidentManager.findIncidentById(incidentId);

        if (incident == null) {
            System.out.println("\nIncident not found.");
            return;
        }

        System.out.println("\nCurrent Status: " + incident.getStatus());

        System.out.println("\nAvailable Status Updates:");
        System.out.println("[1] IN_PROGRESS");
        System.out.println("[2] COMPLETED");

        System.out.print("\nSelect new status: ");

        int choice = readChoice();

        IncidentStatus newStatus;

        if (choice == 1) {
            newStatus = IncidentStatus.IN_PROGRESS;
        } else if (choice == 2) {
            newStatus = IncidentStatus.COMPLETED;
        } else {
            System.out.println("\nInvalid status selection.");
            return;
        }

        try {

            incidentManager.updateIncidentStatus(
                    incidentId,
                    newStatus
            );

            System.out.println("\nIncident status successfully updated.");
            System.out.println("Incident ID : " + incidentId);
            System.out.println("New Status  : " + newStatus);

        } catch (IllegalArgumentException e) {

            System.out.println("\nUnable to update status: " + e.getMessage());

        } catch (IllegalStateException e) {

            System.out.println("\nUnable to update status: " + e.getMessage());

        } catch (java.io.IOException e) {

            System.out.println("\nUnable to save status update: " + e.getMessage());
        }
    }

    //Convert input into list
    private List<String> parseListInput(String input) {

        List<String> values = new ArrayList<>();

        String[] items = input.split(",");

        for (String item : items) {
            String value = item.trim();

            if (!value.isEmpty()) {
                values.add(value);
            }
        }
        return values;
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
