
package util;

import model.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReportGeneratorTest {

    private ReportGenerator reportGenerator;

    private User reporter;
    private RescueCoordinator coordinator;

    private static final String REPORT_DIRECTORY = "reports";

    @BeforeEach
    void setup() {

        reportGenerator = new ReportGenerator();

        reporter = new User(
                "Test Reporter",
                "0771234567"
        );

        coordinator = new RescueCoordinator(
                "RC001",
                "Test Coordinator",
                "0711234567"
        );

        deleteReportFiles();
    }

    @Test
    void testGenerateReports() throws Exception {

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
        reportGenerator.generateReports(incidents);

        File pendingFile = new File(
                REPORT_DIRECTORY + File.separator + "pending_incidents_report.txt"
        );

        File completedFile = new File(
                REPORT_DIRECTORY + File.separator + "completed_incidents_report.txt"
        );

        assertTrue(pendingFile.exists());
        assertTrue(completedFile.exists());

        String pendingContent = Files.readString(pendingFile.toPath());
        String completedContent = Files.readString(completedFile.toPath());

        assertTrue(pendingContent.contains("PENDING INCIDENTS REPORT"));
        assertTrue(pendingContent.contains("Total Incidents: 1"));
        assertTrue(pendingContent.contains("INC001"));
        assertTrue(pendingContent.contains("Kandy"));

        assertFalse(pendingContent.contains("INC002"));

        assertTrue(completedContent.contains("COMPLETED INCIDENTS REPORT"));
        assertTrue(completedContent.contains("Total Incidents: 1"));
        assertTrue(completedContent.contains("INC002"));
        assertTrue(completedContent.contains("Peradeniya"));

        assertFalse(completedContent.contains("INC001"));
    }

    @Test
    void testGenerateReportsWithEmptyList() throws Exception {

        reportGenerator.generateReports(new ArrayList<>());

        File pendingFile = new File(
                REPORT_DIRECTORY + File.separator + "pending_incidents_report.txt"
        );

        File completedFile = new File(
                REPORT_DIRECTORY + File.separator + "completed_incidents_report.txt"
        );

        assertTrue(pendingFile.exists());
        assertTrue(completedFile.exists());

        String pendingContent = Files.readString(pendingFile.toPath());
        String completedContent = Files.readString(completedFile.toPath());

        assertTrue(pendingContent.contains("Total Incidents: 0"));
        assertTrue(pendingContent.contains("No incidents found."));

        assertTrue(completedContent.contains("Total Incidents: 0"));
        assertTrue(completedContent.contains("No incidents found."));
    }

    @Test
    void testGenerateReportsWithNullList() {

        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> reportGenerator.generateReports(null)
        );

        assertEquals("Incident list cannot be null.", exception.getMessage());
    }

    // Delete generated report files
    private void deleteReportFiles() {

        File pendingFile = new File(
                REPORT_DIRECTORY + File.separator + "pending_incidents_report.txt"
        );

        File completedFile = new File(
                REPORT_DIRECTORY + File.separator + "completed_incidents_report.txt"
        );

        if (pendingFile.exists()) {
            pendingFile.delete();
        }

        if (completedFile.exists()) {
            completedFile.delete();
        }
    }
}