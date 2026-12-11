package util;

import model.IncidentStatus;
import model.RescueIncident;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ReportGenerator {

    private static final String REPORT_DIRECTORY = "reports";

    public void generateReports(List<RescueIncident> incidents)
            throws IOException {

        if (incidents == null) {
            throw new IllegalArgumentException(
                    "Incident list cannot be null."
            );
        }

        List<RescueIncident> pendingIncidents = new ArrayList<>();
        List<RescueIncident> completedIncidents = new ArrayList<>();

        for (RescueIncident incident : incidents) {

            if (incident == null) {
                continue;
            }

            if (incident.getStatus() == IncidentStatus.COMPLETED) {
                completedIncidents.add(incident);
            } else {
                pendingIncidents.add(incident);
            }
        }

        generatePendingReport(pendingIncidents);
        generateCompletedReport(completedIncidents);
    }

    // Generate pending incidents report
    private void generatePendingReport(
            List<RescueIncident> incidents) throws IOException {

        String fileName = REPORT_DIRECTORY + File.separator + "pending_incidents_report.txt";

        writeReport(fileName, "PENDING INCIDENTS REPORT", incidents);
    }

    // Generate completed incident
    private void generateCompletedReport(
            List<RescueIncident> incidents) throws IOException {

        String fileName = REPORT_DIRECTORY + File.separator + "completed_incidents_report.txt";

        writeReport(fileName, "COMPLETED INCIDENTS REPORT", incidents);
    }

    // write into a txt file
    private void writeReport(
            String fileName,
            String reportTitle,
            List<RescueIncident> incidents) throws IOException {

        File directory = new File(REPORT_DIRECTORY);

        if (!directory.exists()) {
            directory.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {

            writer.write("========================================");
            writer.newLine();
            writer.write(reportTitle);
            writer.newLine();
            writer.write("========================================");
            writer.newLine();
            writer.newLine();

            writer.write("Total Incidents: " + incidents.size());
            writer.newLine();
            writer.newLine();

            if (incidents.isEmpty()) {
                writer.write("No incidents found.");
                writer.newLine();

            } else {

                for (RescueIncident incident : incidents) {
                    writer.write("----------------------------------------");
                    writer.newLine();

                    writer.write("Incident ID: " + incident.getIncidentId());
                    writer.newLine();

                    writer.write("Animal Type: " + incident.getAnimal().getAnimalType());
                    writer.newLine();

                    writer.write("Animal Condition: " + incident.getAnimal().getCondition());
                    writer.newLine();

                    writer.write("Number of Animals: " + incident.getAnimal().getNumberOfAnimals());
                    writer.newLine();

                    writer.write("Location: " + incident.getLocation());
                    writer.newLine();

                    writer.write("Immediate Danger: " + incident.isImmediateDanger());
                    writer.newLine();

                    writer.write("Priority: " + incident.getPriority());
                    writer.newLine();

                    writer.write("Status: " + incident.getStatus());
                    writer.newLine();

                    String assignedTeamId = incident.getAssignedTeamId();

                    if (assignedTeamId == null) {
                        writer.write("Assigned Team: Not assigned");
                    } else {
                        writer.write(
                                "Assigned Team: " + assignedTeamId
                        );
                    }
                    writer.newLine();

                    writer.write("Reporter: " + incident.getReporter().getName());
                    writer.newLine();

                    writer.write("Reporter Contact: " + incident.getReporter().getContactNumber());
                    writer.newLine();

                    writer.newLine();
                }
            }

            writer.write("========================================");
            writer.newLine();
            writer.write("END OF REPORT");
            writer.newLine();
        }
    }
}
