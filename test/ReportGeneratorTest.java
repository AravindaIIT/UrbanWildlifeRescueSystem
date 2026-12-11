import model.*;
import util.ReportGenerator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReportGeneratorTest {

    public static void main(String[] args) {

        // creating sample data
        try {
            User reporter = new User(
                    "Test Reporter",
                    "0771234567"
            );

            RescueCoordinator coordinator = new RescueCoordinator(
                    "RC001",
                    "Test Coordinator",
                    "0711234567"
            );

            Bird bird = new Bird("Injured", 2);

            RescueIncident pendingIncident = new RescueIncident(
                    "INC001",
                    bird,
                    "Kandy",
                    true,
                    new ArrayList<>(Arrays.asList("First aid")),
                    reporter,
                    coordinator
            );

            pendingIncident.setPriority(IncidentPriority.HIGH);

            Mammal mammal = new Mammal("Stable", 1);

            RescueIncident completedIncident = new RescueIncident(
                    "INC002",
                    mammal,
                    "Peradeniya",
                    false,
                    new ArrayList<>(),
                    reporter,
                    coordinator
            );

            completedIncident.setPriority(IncidentPriority.LOW);
            completedIncident.setStatus(IncidentStatus.COMPLETED);

            //Add incidents to list
            List<RescueIncident> incidents = new ArrayList<>();

            incidents.add(pendingIncident);
            incidents.add(completedIncident);

            //report generation
            ReportGenerator reportGenerator = new ReportGenerator();

            reportGenerator.generateReports(incidents);

            System.out.println("Report generation test completed.");
            System.out.println("Check the reports folder.");
            System.out.println("Expected files:");
            System.out.println("1. pending_incidents_report.txt");
            System.out.println("2. completed_incidents_report.txt");

        } catch (Exception e) {
            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
