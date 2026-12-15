package ui;

import model.*;
import service.IncidentManager;
import service.IncidentPriorityCalculator;
import service.RescueTeamManager;
import service.TeamMatchingService;
import util.ReportGenerator;

import parser.Parser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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
                    viewAllIncidents();
                    waitForEnter();
                    break;

                case 2:
                    searchIncident();
                    waitForEnter();
                    break;

                case 3:
                    assessIncidentPriority();
                    waitForEnter();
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
                    generateRescueReports();
                    waitForEnter();
                    break;

                case 9:
                    back = true;
                    break;

                default:
                    displayHelper.displayMessage("Invalid choice. Please try again.");
                    waitForEnter();
            }
        }
    }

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
                    viewAssignedIncidents();
                    waitForEnter();
                    break;

                case 2:
                    viewTeamIncidentDetails();
                    waitForEnter();
                    break;

                case 3:
                    updateTeamRescueStatus();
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

        displayHelper.displayHeading("REPORT NEW INCIDENT");

        try {

            System.out.println("\nAnimal Information");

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

            System.out.println("\nIncident Information");

            System.out.print("Enter incident location: ");
            String location = scanner.nextLine().trim();

            System.out.print("Is the animal in immediate danger? (Yes/No): ");
            String dangerInput = scanner.nextLine().trim();

            System.out.print("Enter special requirements (separate multiple items with |, or press Enter if none): ");
            String requirementsInput = scanner.nextLine().trim();

            System.out.println("\nReporter Information");

            System.out.print("Enter your name: ");
            String reporterName = scanner.nextLine().trim();

            System.out.print("Enter your contact number: ");
            String reporterContact = scanner.nextLine().trim();

            Parser parser = new Parser();

            Animal animal = parser.parseAnimal(
                    animalType,
                    animalCategory,
                    condition,
                    numberOfAnimals
            );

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

            User reporter = new User(
                    reporterName,
                    reporterContact
            );

            String incidentId = incidentManager.generateIncidentId();

            List<String> specialRequirements = new ArrayList<>(
                    parser.parseList(requirementsInput)
            );

            RescueIncident incident = new RescueIncident(
                    incidentId,
                    animal,
                    location,
                    immediateDanger,
                    specialRequirements,
                    reporter,
                    null
            );

            incidentManager.addIncident(incident);

            System.out.println("\nIncident successfully reported!");
            System.out.println("Incident ID: " + incidentId);
            System.out.println("The rescue coordination team can now review your incident.");

        } catch (IllegalArgumentException e) {

            System.out.println("\nInvalid incident information: " + e.getMessage());

        } catch (IOException e) {

            System.out.println("\nUnable to save the incident: " + e.getMessage());
        }
    }

    private void viewReportedIncidents() {

        displayHelper.displayHeading("VIEW REPORTED INCIDENTS");

        System.out.print("Enter your contact number: ");
        String contactNumber = scanner.nextLine().trim();

        List<RescueIncident> reportedIncidents = new ArrayList<>();

        for (RescueIncident incident : incidentManager.getAllIncidents()) {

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

        for (RescueIncident incident : reportedIncidents) {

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

    private void viewAllIncidents() {

        displayHelper.displayHeading("ALL WILDLIFE INCIDENTS");

        List<RescueIncident> incidents = incidentManager.getAllIncidents();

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

        for (RescueIncident incident : incidents) {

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

    private void searchIncident() {

        displayHelper.displayHeading("SEARCH INCIDENT");

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        RescueIncident incident =
                incidentManager.findIncidentById(incidentId);

        if (incident == null) {
            System.out.println("\nNo incident found with ID: " + incidentId);
            return;
        }

        displayIncidentDetails(incident);
    }

    private void displayIncidentDetails(RescueIncident incident) {

        displayHelper.displayHeading("INCIDENT DETAILS");

        displayHelper.displaySeparator();

        System.out.println("Incident ID       : " + incident.getIncidentId());
        System.out.println("Animal Type       : " + incident.getAnimal().getAnimalType());
        System.out.println("Animal Condition  : " + incident.getAnimal().getCondition());
        System.out.println("Number of Animals : " + incident.getAnimal().getNumberOfAnimals());
        System.out.println("Location          : " + incident.getLocation());
        System.out.println("Immediate Danger  : " + incident.isImmediateDanger());
        System.out.println("Priority          : " + incident.getPriority());
        System.out.println("Status            : " + incident.getStatus());

        if (incident.getAssignedTeamId() == null) {
            System.out.println("Assigned Team     : Not assigned");
        } else {
            System.out.println("Assigned Team     : " + incident.getAssignedTeamId());
        }

        System.out.println("Special Requirements: "
                + String.join(", ", incident.getSpecialRequirements()));

        displayHelper.displaySeparator();
    }

    private void assessIncidentPriority() {

        displayHelper.displayHeading("ASSESS INCIDENT PRIORITY");

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        try {

            IncidentPriority priority =
                    incidentManager.assessIncidentPriority(incidentId);

            System.out.println("\nIncident priority successfully assessed.");
            System.out.println("Incident ID : " + incidentId);
            System.out.println("Priority    : " + priority);

        } catch (IllegalArgumentException e) {

            System.out.println("\nUnable to assess priority: " + e.getMessage());

        } catch (IOException e) {

            System.out.println("\nUnable to save priority: " + e.getMessage());
        }
    }

    private void registerRescueTeam() {

        displayHelper.displayHeading("REGISTER RESCUE TEAM");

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

        try {

            int maxIncidents = Integer.parseInt(scanner.nextLine().trim());

            List<String> supportedAnimalTypes = parseListInput(animalTypesInput);
            List<String> rescueSkills = parseListInput(rescueSkillsInput);
            List<String> availableEquipment = parseListInput(equipmentInput);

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

        } catch (IOException e) {

            System.out.println("\nUnable to save rescue team: " + e.getMessage());
        }
    }

    private void findSuitableRescueTeams() {

        displayHelper.displayHeading("FIND SUITABLE RESCUE TEAMS");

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

            tableDisplay.displayTable(headers, rows);

        } catch (IllegalArgumentException e) {

            System.out.println("\nUnable to find suitable teams: " + e.getMessage());

        } catch (IllegalStateException e) {

            System.out.println("\nSystem error: " + e.getMessage());
        }
    }

    private void assignRescueTeam() {

        displayHelper.displayHeading("ASSIGN RESCUE TEAM");

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        try {

            List<RescueTeam> suitableTeams =
                    incidentManager.findSuitableTeams(incidentId);

            if (suitableTeams.isEmpty()) {
                System.out.println("\nNo suitable rescue teams are available.");
                return;
            }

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

        } catch (IllegalStateException e) {

            System.out.println("\nUnable to assign rescue team: " + e.getMessage());

        } catch (IOException e) {

            System.out.println("\nUnable to save assignment: " + e.getMessage());
        }
    }

    private void updateIncidentStatus() {

        displayHelper.displayHeading("UPDATE INCIDENT STATUS");

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        RescueIncident incident =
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

            incidentManager.updateIncidentStatus(incidentId, newStatus);

            System.out.println("\nIncident status successfully updated.");
            System.out.println("Incident ID : " + incidentId);
            System.out.println("New Status  : " + newStatus);

        } catch (IllegalArgumentException e) {

            System.out.println("\nUnable to update status: " + e.getMessage());

        } catch (IllegalStateException e) {

            System.out.println("\nUnable to update status: " + e.getMessage());

        } catch (IOException e) {

            System.out.println("\nUnable to save status update: " + e.getMessage());
        }
    }

    private void generateRescueReports() {

        try {

            reportGenerator.generateReports(
                    incidentManager.getAllIncidents()
            );

            displayHelper.displayMessage(
                    "Rescue reports generated successfully."
            );

            displayHelper.displayMessage(
                    "Reports saved in the 'reports' folder."
            );

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage(
                    "Unable to generate reports: " + e.getMessage()
            );

        } catch (IOException e) {

            displayHelper.displayMessage(
                    "Error saving reports: " + e.getMessage()
            );
        }
    }

    private void viewAssignedIncidents() {

        displayHelper.displayHeading("VIEW ASSIGNED INCIDENTS");

        System.out.print("Enter your Rescue Team ID: ");
        String teamId = scanner.nextLine().trim();

        try {

            List<RescueIncident> assignedIncidents =
                    incidentManager.getIncidentsByTeamId(teamId);

            if (assignedIncidents.isEmpty()) {
                System.out.println("\nNo incidents are currently assigned to this team.");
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

            for (RescueIncident incident : assignedIncidents) {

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

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage(
                    "Unable to retrieve incidents: " + e.getMessage()
            );
        }
    }

    private void viewTeamIncidentDetails() {

        displayHelper.displayHeading("VIEW INCIDENT DETAILS");

        System.out.print("Enter your Rescue Team ID: ");
        String teamId = scanner.nextLine().trim();

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        try {

            RescueIncident incident =
                    incidentManager.findIncidentById(incidentId);

            if (incident == null) {
                System.out.println("\nIncident not found.");
                return;
            }

            if (incident.getAssignedTeamId() == null
                    || !incident.getAssignedTeamId().equalsIgnoreCase(teamId)) {

                System.out.println("\nThis incident is not assigned to your team.");
                return;
            }

            displayIncidentDetails(incident);

        } catch (IllegalArgumentException e) {

            System.out.println("\nUnable to retrieve incident: " + e.getMessage());
        }
    }

    private void updateTeamRescueStatus() {

        displayHelper.displayHeading("UPDATE RESCUE STATUS");

        System.out.print("Enter your Rescue Team ID: ");
        String teamId = scanner.nextLine().trim();

        System.out.print("Enter Incident ID: ");
        String incidentId = scanner.nextLine().trim();

        RescueIncident incident =
                incidentManager.findIncidentById(incidentId);

        if (incident == null) {
            System.out.println("\nIncident not found.");
            return;
        }

        if (incident.getAssignedTeamId() == null
                || !incident.getAssignedTeamId().equalsIgnoreCase(teamId)) {

            System.out.println("\nThis incident is not assigned to your team.");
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

            incidentManager.updateIncidentStatus(incidentId, newStatus);

            System.out.println("\nRescue status successfully updated.");
            System.out.println("Incident ID : " + incidentId);
            System.out.println("New Status  : " + newStatus);

        } catch (IllegalArgumentException e) {

            System.out.println("\nUnable to update status: " + e.getMessage());

        } catch (IllegalStateException e) {

            System.out.println("\nUnable to update status: " + e.getMessage());

        } catch (IOException e) {

            System.out.println("\nUnable to save status update: " + e.getMessage());
        }
    }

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

        System.out.println("\nPress ENTER to continue...");
        scanner.nextLine();
    }

    private int readChoice() {

        try {

            return Integer.parseInt(scanner.nextLine().trim());

        } catch (NumberFormatException e) {

            return -1;
        }
    }
}
