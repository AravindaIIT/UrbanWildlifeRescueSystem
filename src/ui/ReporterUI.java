
package ui;

import model.*;
import parser.Parser;
import service.IncidentManager;
import ui.helper.DisplayHelper;
import ui.helper.InputHelper;
import ui.helper.IncidentDisplayHelper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ReporterUI {

    private final DisplayHelper displayHelper;
    private final InputHelper inputHelper;
    private final IncidentDisplayHelper incidentDisplayHelper;

    private final IncidentManager incidentManager;
    private final Parser parser;

    public ReporterUI(
            DisplayHelper displayHelper,
            InputHelper inputHelper,
            IncidentDisplayHelper incidentDisplayHelper,
            IncidentManager incidentManager,
            Parser parser) {

        this.displayHelper = displayHelper;
        this.inputHelper = inputHelper;
        this.incidentDisplayHelper = incidentDisplayHelper;
        this.incidentManager = incidentManager;
        this.parser = parser;
    }

    public void displayReporterMenu() {

        boolean back = false;

        String[] options = {
                "Report a Wildlife Incident",
                "View Reported Incidents",
                "Back to Main Menu"
        };

        while (!back) {

            displayHelper.displayMenu(
                    "REPORTER MENU",
                    options
            );

            int choice = inputHelper.readChoice(
                    "Select an option: ",
                    1,
                    3
            );

            switch (choice) {

                case 1:
                    reportNewIncident();
                    inputHelper.waitForEnter();
                    break;

                case 2:
                    viewReportedIncidents();
                    inputHelper.waitForEnter();
                    break;

                case 3:
                    back = true;
                    break;

                default:
                    break;
            }
        }
    }

    private void reportNewIncident() {

        displayHelper.displayHeading("REPORT A WILDLIFE INCIDENT");

        try {

            String animalType = inputHelper.readText(
                    "Enter Animal Type (Bird/Mammal/Reptile/Aquatic Animal): "
            );

            String animalCategory = "";

            if (animalType.equalsIgnoreCase("Aquatic Animal")) {

                animalCategory = inputHelper.readText(
                        "Enter Aquatic Animal Category (or leave blank): "
                );
            }

            String condition = inputHelper.readText(
                    "Enter Animal Condition: "
            );

            int numberOfAnimals = inputHelper.readInt(
                    "Enter Number of Animals: "
            );

            String location = inputHelper.readText(
                    "Enter Incident Location: "
            );

            boolean immediateDanger = inputHelper.readYesNo(
                    "Is the animal in immediate danger? (yes/no): "
            );

            List<String> specialRequirements = inputHelper.readList(
                    "Enter Special Requirements (comma-separated, if any): "
            );

            displayHelper.displayHeading("REPORTER DETAILS");

            String reporterName = inputHelper.readText(
                    "Enter Your Name: "
            );

            String reporterContact = inputHelper.readText(
                    "Enter Your Contact Number: "
            );

            Animal animal = parser.parseAnimal(
                    animalType,
                    animalCategory,
                    condition,
                    String.valueOf(numberOfAnimals)
            );

            User reporter = new User(
                    reporterName,
                    reporterContact
            );

            String incidentId = incidentManager.generateIncidentId();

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

            displayHelper.displayMessage(
                    "Wildlife incident reported successfully."
            );

            displayHelper.displayMessage(
                    "Your Incident ID: " + incidentId
            );

        } catch (IllegalArgumentException e) {

            displayHelper.displayMessage(
                    "Unable to report incident: " + e.getMessage()
            );

        } catch (IOException e) {

            displayHelper.displayMessage(
                    "Unable to save incident: " + e.getMessage()
            );
        }
    }

    private void viewReportedIncidents() {

        displayHelper.displayHeading("MY REPORTED INCIDENTS");

        String reporterContact = inputHelper.readText(
                "Enter your Contact Number: "
        );

        List<RescueIncident> reportedIncidents = new ArrayList<>();

        for (RescueIncident incident : incidentManager.getAllIncidents()) {

            if (incident.getReporter().getContactNumber()
                    .equalsIgnoreCase(reporterContact)) {

                reportedIncidents.add(incident);
            }
        }

        if (reportedIncidents.isEmpty()) {

            displayHelper.displayMessage(
                    "No incidents found for this contact number."
            );

            return;
        }

        incidentDisplayHelper.displayIncidentTable(reportedIncidents);
    }
}
