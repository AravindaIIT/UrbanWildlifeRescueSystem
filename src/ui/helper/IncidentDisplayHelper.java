package ui.helper;

import model.RescueIncident;

import java.util.ArrayList;
import java.util.List;

public class IncidentDisplayHelper {

    private final TableDisplay tableDisplay;
    private final DisplayHelper displayHelper;

    public IncidentDisplayHelper(TableDisplay tableDisplay, DisplayHelper displayHelper) {

        if (tableDisplay == null || displayHelper == null) {
            throw new IllegalArgumentException("Display helpers cannot be null.");
        }

        this.tableDisplay = tableDisplay;
        this.displayHelper = displayHelper;
    }

    //Organize incidents into a table
    public void displayIncidentTable(List<RescueIncident> incidents) {

        if (incidents == null) {
            throw new IllegalArgumentException("Incident list cannot be null.");
        }

        String[] headers = {"Incident ID", "Animal Type", "Location", "Priority", "Status"};

        List<String[]> rows = new ArrayList<>();

        for (RescueIncident incident : incidents) {

            if (incident == null) {
                continue;
            }

            String[] row = {incident.getIncidentId(), incident.getAnimal().getAnimalType(), incident.getLocation(), incident.getPriority().name(), incident.getStatus().name()};

            rows.add(row);
        }

        tableDisplay.displayTable(headers, rows);
    }


    public void displayIncidentDetails(RescueIncident incident) {

        if (incident == null) {
            displayHelper.displayError("Incident not found.");
            return;
        }

        displayHelper.displayHeading("INCIDENT DETAILS");

        System.out.println("Incident ID: " + incident.getIncidentId());

        System.out.println("Animal Type: " + incident.getAnimal().getAnimalType());

        System.out.println("Animal Condition: " + incident.getAnimal().getCondition());

        System.out.println("Number of Animals: " + incident.getAnimal().getNumberOfAnimals());

        System.out.println("Location: " + incident.getLocation());

        System.out.println("Immediate Danger: " + incident.isImmediateDanger());

        System.out.println("Special Requirements: ");

        if (incident.getSpecialRequirements().isEmpty()) {
            System.out.println("None");
        } else {
            for (String requirement : incident.getSpecialRequirements()) {
                System.out.println("- " + requirement);
            }
        }

        System.out.println("Reporter: " + incident.getReporter().getName());

        System.out.println("Reporter Contact: " + incident.getReporter().getContactNumber());

        System.out.println("Priority: " + incident.getPriority());

        System.out.println("Status: " + incident.getStatus());

        System.out.println("Assigned Team ID: ");

        if (incident.getAssignedTeamId() == null) {
            System.out.println("Not assigned");
        } else {
            System.out.println(incident.getAssignedTeamId());
        }

        displayHelper.displaySeparator();
    }
}
