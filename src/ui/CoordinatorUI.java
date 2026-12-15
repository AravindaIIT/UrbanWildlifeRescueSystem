package ui;

import model.*;
import service.IncidentManager;
import service.RescueTeamManager;
import ui.helper.DisplayHelper;
import ui.helper.InputHelper;
import ui.helper.IncidentDisplayHelper;
import ui.helper.TableDisplay;
import util.ReportGenerator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CoordinatorUI {

    private final DisplayHelper displayHelper;
    private final InputHelper inputHelper;
    private final IncidentDisplayHelper incidentDisplayHelper;
    private final TableDisplay tableDisplay;

    private final IncidentManager incidentManager;
    private final RescueTeamManager rescueTeamManager;
    private final ReportGenerator reportGenerator;

    public CoordinatorUI(DisplayHelper displayHelper, InputHelper inputHelper, IncidentDisplayHelper incidentDisplayHelper, TableDisplay tableDisplay, IncidentManager incidentManager, RescueTeamManager rescueTeamManager, ReportGenerator reportGenerator) {

        this.displayHelper = displayHelper;
        this.inputHelper = inputHelper;
        this.incidentDisplayHelper = incidentDisplayHelper;
        this.tableDisplay = tableDisplay;
        this.incidentManager = incidentManager;
        this.rescueTeamManager = rescueTeamManager;
        this.reportGenerator = reportGenerator;
    }

    public void displayCoordinatorMenu() {

        boolean back = false;

        String[] options = {"View All Incidents", "Search for an Incident", "Assess Incident Priority", "Register Rescue Team", "Find Suitable Rescue Teams", "Assign Rescue Team", "Update Incident Status", "Generate Rescue Reports", "Back to Main Menu"};

        while (!back) {

            displayHelper.displayMenu("RESCUE COORDINATOR MENU", options);

            int choice = inputHelper.readChoice("Select an option: ", 1, 9);

            switch (choice) {

                case 1:
                    viewAllIncidents();
                    inputHelper.waitForEnter();
                    break;

                case 2:
                    searchIncident();
                    inputHelper.waitForEnter();
                    break;

                case 3:
                    assessIncidentPriority();
                    inputHelper.waitForEnter();
                    break;

                case 4:
                    registerRescueTeam();
                    inputHelper.waitForEnter();
                    break;

                case 5:
                    findSuitableRescueTeams();
                    inputHelper.waitForEnter();
                    break;

                case 6:
                    assignRescueTeam();
                    inputHelper.waitForEnter();
                    break;

                case 7:
                    updateIncidentStatus();
                    inputHelper.waitForEnter();
                    break;

                case 8:
                    generateRescueReports();
                    inputHelper.waitForEnter();
                    break;

                case 9:
                    back = true;
                    break;

                default:
                    break;
            }
        }
    }

    private void viewAllIncidents() {

        displayHelper.displayHeading("ALL WILDLIFE INCIDENTS");

        List<RescueIncident> incidents = incidentManager.getAllIncidents();

        if (incidents.isEmpty()) {
            displayHelper.displayMessage("No incidents have been reported yet.");
            return;
        }

        incidentDisplayHelper.displayIncidentTable(incidents);
    }

    private void searchIncident() {

        displayHelper.displayHeading("SEARCH INCIDENT");

        String incidentId = inputHelper.readText("Enter Incident ID: ");

        RescueIncident incident = incidentManager.findIncidentById(incidentId);

        if (incident == null) {
            displayHelper.displayMessage("No incident found with ID: " + incidentId);
            return;
        }

        incidentDisplayHelper.displayIncidentDetails(incident);
    }

    private void assessIncidentPriority() {

        displayHelper.displayHeading("ASSESS INCIDENT PRIORITY");

        String incidentId = inputHelper.readText("Enter Incident ID: ");

        try {

            IncidentPriority priority = incidentManager.assessIncidentPriority(incidentId);

            displayHelper.displayMessage("Incident priority successfully assessed.");

            displayHelper.displayMessage("Incident ID : " + incidentId);
            displayHelper.displayMessage("Priority    : " + priority);

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage("Unable to assess priority: " + e.getMessage());

        } catch (IOException e) {

            displayHelper.displayMessage("Unable to save priority: " + e.getMessage());
        }
    }

    private void registerRescueTeam() {

        displayHelper.displayHeading("REGISTER RESCUE TEAM");

        String teamId = inputHelper.readText("Enter Team ID: ");

        String teamName = inputHelper.readText("Enter Team Name: ");

        List<String> supportedAnimalTypes = inputHelper.readList("Enter Supported Animal Types (comma-separated): ");

        List<String> rescueSkills = inputHelper.readList("Enter Rescue Skills (comma-separated): ");

        List<String> availableEquipment = inputHelper.readList("Enter Available Equipment (comma-separated): ");

        try {

            int maxIncidents = inputHelper.readInt("Enter Maximum Simultaneous Incidents: ");

            RescueTeam team = new RescueTeam(teamId, teamName, new ArrayList<RescueTeamMember>(), supportedAnimalTypes, rescueSkills, availableEquipment, maxIncidents);

            rescueTeamManager.addTeam(team);

            displayHelper.displayMessage("Rescue team registered successfully.");

            displayHelper.displayMessage("Team ID   : " + team.getTeamId());

            displayHelper.displayMessage("Team Name : " + team.getTeamName());

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage("Unable to register team: " + e.getMessage());

        } catch (IOException e) {

            displayHelper.displayMessage("Unable to save rescue team: " + e.getMessage());
        }
    }

    private void findSuitableRescueTeams() {

        displayHelper.displayHeading("FIND SUITABLE RESCUE TEAMS");

        String incidentId = inputHelper.readText("Enter Incident ID: ");

        try {

            List<RescueTeam> suitableTeams = incidentManager.findSuitableTeams(incidentId);

            if (suitableTeams.isEmpty()) {
                displayHelper.displayMessage("No suitable rescue teams found for this incident.");
                return;
            }

            displaySuitableTeams(suitableTeams);

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage("Unable to find suitable teams: " + e.getMessage());

        } catch (IllegalStateException e) {

            displayHelper.displayMessage("System error: " + e.getMessage());
        }
    }

    private void assignRescueTeam() {

        displayHelper.displayHeading("ASSIGN RESCUE TEAM");

        String incidentId = inputHelper.readText("Enter Incident ID: ");

        try {

            List<RescueTeam> suitableTeams = incidentManager.findSuitableTeams(incidentId);

            if (suitableTeams.isEmpty()) {
                displayHelper.displayMessage("No suitable rescue teams are available.");
                return;
            }

            displaySuitableTeams(suitableTeams);

            String teamId = inputHelper.readText("Enter the Team ID to assign: ");

            incidentManager.assignRescueTeam(incidentId, teamId);

            displayHelper.displayMessage("Rescue team successfully assigned.");

            displayHelper.displayMessage("Incident ID : " + incidentId);
            displayHelper.displayMessage("Team ID     : " + teamId);

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage("Unable to assign rescue team: " + e.getMessage());

        } catch (IllegalStateException e) {

            displayHelper.displayMessage("Unable to assign rescue team: " + e.getMessage());

        } catch (IOException e) {

            displayHelper.displayMessage("Unable to save assignment: " + e.getMessage());
        }
    }

    private void displaySuitableTeams(List<RescueTeam> suitableTeams) {

        String[] headers = {"Team ID", "Team Name", "Animal Types", "Rescue Skills", "Equipment", "Status"};

        List<String[]> rows = new ArrayList<>();

        for (RescueTeam team : suitableTeams) {

            String[] row = {team.getTeamId(), team.getTeamName(), String.join(", ", team.getSupportedAnimalTypes()), String.join(", ", team.getRescueSkills()), String.join(", ", team.getAvailableEquipment()), team.getStatus().toString()};

            rows.add(row);
        }

        tableDisplay.displayTable(headers, rows);
    }

    private void updateIncidentStatus() {

        displayHelper.displayHeading("UPDATE INCIDENT STATUS");

        String incidentId = inputHelper.readText("Enter Incident ID: ");

        RescueIncident incident = incidentManager.findIncidentById(incidentId);

        if (incident == null) {
            displayHelper.displayMessage("Incident not found.");
            return;
        }

        displayHelper.displayMessage("Current Status: " + incident.getStatus());

        String[] options = {"IN_PROGRESS", "COMPLETED"};

        displayHelper.displayMenu("AVAILABLE STATUS UPDATES", options);

        int choice = inputHelper.readChoice("Select new status: ", 1, 2);

        IncidentStatus newStatus;

        if (choice == 1) {
            newStatus = IncidentStatus.IN_PROGRESS;
        } else {
            newStatus = IncidentStatus.COMPLETED;
        }

        try {

            incidentManager.updateIncidentStatus(incidentId, newStatus);

            displayHelper.displayMessage("Incident status successfully updated.");

            displayHelper.displayMessage("Incident ID : " + incidentId);
            displayHelper.displayMessage("New Status  : " + newStatus);

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage("Unable to update status: " + e.getMessage());

        } catch (IllegalStateException e) {

            displayHelper.displayMessage("Unable to update status: " + e.getMessage());

        } catch (IOException e) {

            displayHelper.displayMessage("Unable to save status update: " + e.getMessage());
        }
    }

    private void generateRescueReports() {

        try {

            reportGenerator.generateReports(incidentManager.getAllIncidents());

            displayHelper.displayMessage("Rescue reports generated successfully.");

            displayHelper.displayMessage("Reports saved in the 'reports' folder.");

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage("Unable to generate reports: " + e.getMessage());

        } catch (IOException e) {

            displayHelper.displayMessage("Error saving reports: " + e.getMessage());
        }
    }
}
