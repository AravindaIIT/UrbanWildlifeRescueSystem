package ui;

import model.IncidentStatus;
import model.RescueIncident;
import service.IncidentManager;
import ui.helper.DisplayHelper;
import ui.helper.InputHelper;
import ui.helper.IncidentDisplayHelper;

import java.io.IOException;
import java.util.List;

public class RescueTeamMemberUI {

    private final DisplayHelper displayHelper;
    private final InputHelper inputHelper;
    private final IncidentDisplayHelper incidentDisplayHelper;
    private final IncidentManager incidentManager;

    public RescueTeamMemberUI(DisplayHelper displayHelper, InputHelper inputHelper, IncidentDisplayHelper incidentDisplayHelper, IncidentManager incidentManager) {

        this.displayHelper = displayHelper;
        this.inputHelper = inputHelper;
        this.incidentDisplayHelper = incidentDisplayHelper;
        this.incidentManager = incidentManager;
    }

    public void displayRescueTeamMemberMenu() {

        boolean back = false;

        String[] options = {"View Assigned Incidents", "View Incident Details", "Update Rescue Status", "Back to Main Menu"};

        while (!back) {

            displayHelper.displayMenu("RESCUE TEAM MEMBER MENU", options);

            int choice = inputHelper.readChoice("Select an option: ", 1, 4);

            switch (choice) {

                case 1:
                    viewAssignedIncidents();
                    inputHelper.waitForEnter();
                    break;

                case 2:
                    viewIncidentDetails();
                    inputHelper.waitForEnter();
                    break;

                case 3:
                    updateRescueStatus();
                    inputHelper.waitForEnter();
                    break;

                case 4:
                    back = true;
                    break;

                default:
                    break;
            }
        }
    }

    private void viewAssignedIncidents() {

        displayHelper.displayHeading("ASSIGNED INCIDENTS");

        String teamId = inputHelper.readText("Enter your Rescue Team ID: ");

        List<RescueIncident> incidents = incidentManager.getIncidentsByTeamId(teamId);

        if (incidents.isEmpty()) {

            displayHelper.displayMessage("No incidents are currently assigned to this team.");

            return;
        }

        incidentDisplayHelper.displayIncidentTable(incidents);
    }

    private void viewIncidentDetails() {

        displayHelper.displayHeading("VIEW INCIDENT DETAILS");

        String teamId = inputHelper.readText("Enter your Rescue Team ID: ");

        String incidentId = inputHelper.readText("Enter Incident ID: ");

        RescueIncident incident = incidentManager.findIncidentById(incidentId);

        if (incident == null) {

            displayHelper.displayMessage("Incident not found.");
            return;
        }

        if (incident.getAssignedTeamId() == null || !incident.getAssignedTeamId().equalsIgnoreCase(teamId)) {

            displayHelper.displayMessage("This incident is not assigned to your rescue team.");

            return;
        }

        incidentDisplayHelper.displayIncidentDetails(incident);
    }

    private void updateRescueStatus() {

        displayHelper.displayHeading("UPDATE RESCUE STATUS");

        String teamId = inputHelper.readText("Enter your Rescue Team ID: ");

        String incidentId = inputHelper.readText("Enter Incident ID: ");

        RescueIncident incident = incidentManager.findIncidentById(incidentId);

        if (incident == null) {

            displayHelper.displayMessage("Incident not found.");
            return;
        }

        if (incident.getAssignedTeamId() == null || !incident.getAssignedTeamId().equalsIgnoreCase(teamId)) {

            displayHelper.displayMessage("This incident is not assigned to your rescue team.");

            return;
        }

        IncidentStatus currentStatus = incident.getStatus();

        displayHelper.displayMessage("Current Status: " + currentStatus);

        String[] options;

        if (currentStatus == IncidentStatus.ASSIGNED) {

            options = new String[]{"IN_PROGRESS", "COMPLETED"};

        } else if (currentStatus == IncidentStatus.IN_PROGRESS) {

            options = new String[]{"COMPLETED"};

        } else {

            displayHelper.displayMessage("This incident cannot be updated from its current status.");

            return;
        }

        displayHelper.displayMenu("AVAILABLE STATUS UPDATES", options);

        int choice = inputHelper.readChoice("Select new status: ", 1, options.length);

        IncidentStatus newStatus;

        if (currentStatus == IncidentStatus.ASSIGNED && choice == 1) {
            newStatus = IncidentStatus.IN_PROGRESS;
        } else {
            newStatus = IncidentStatus.COMPLETED;
        }

        try {

            incidentManager.updateIncidentStatus(incidentId, newStatus);

            displayHelper.displayMessage("Rescue status successfully updated.");

            displayHelper.displayMessage("Incident ID : " + incidentId);

            displayHelper.displayMessage("New Status  : " + newStatus);

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage("Unable to update rescue status: " + e.getMessage());

        } catch (IllegalStateException e) {

            displayHelper.displayMessage("Unable to update rescue status: " + e.getMessage());

        } catch (IOException e) {

            displayHelper.displayMessage("Unable to save rescue status: " + e.getMessage());
        }
    }
}
