package service;

import data.CSVFileManager;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import parser.Parser;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IncidentManagerTest {

    @TempDir
    Path tempDirectory;

    private IncidentManager incidentManager;
    private CSVFileManager csvFileManager;
    private Parser parser;

    private User reporter;
    private RescueCoordinator coordinator;

    @BeforeEach
    void setUp() throws IOException {
        csvFileManager = new CSVFileManager(
                tempDirectory.resolve("incidents.csv").toString(),
                tempDirectory.resolve("rescue_teams.csv").toString(),
                tempDirectory.resolve("team_members.csv").toString()
        );

        parser = new Parser();
        incidentManager = new IncidentManager(csvFileManager, parser);

        reporter = new User("Test Reporter", "0771234567");
        coordinator = new RescueCoordinator(
                "RC001",
                "Test Coordinator",
                "0711234567"
        );
    }

    private RescueIncident createIncident(String incidentId) {
        return new RescueIncident(
                incidentId,
                new Bird("Injured", 2),
                "Kandy",
                true,
                new ArrayList<>(),
                reporter,
                coordinator
        );



    }

    private RescueTeam createRescueTeam(String teamId) {
        return new RescueTeam(
                teamId,
                "Wildlife Rescue Team",
                new ArrayList<>(),
                List.of("Bird", "Mammal"),
                List.of("Animal Rescue"),
                List.of("First Aid Kit"),
                3
        );
    }

    @Test
    void testAddIncident() throws IOException {
        RescueIncident incident = createIncident("INC001");

        incidentManager.addIncident(incident);

        assertEquals(1, incidentManager.getAllIncidents().size());
        assertEquals("INC001",
                incidentManager.findIncidentById("INC001").getIncidentId());

        assertEquals(1, csvFileManager.readIncidentRows().size());
    }

    @Test
    void testAddNullIncident() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> incidentManager.addIncident(null)
        );

        assertEquals("Incident cannot be null.", exception.getMessage());
    }

    @Test
    void testAddDuplicateIncident() throws IOException {
        incidentManager.addIncident(createIncident("INC001"));

        RescueIncident duplicateIncident = createIncident("INC001");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> incidentManager.addIncident(duplicateIncident)
        );

        assertEquals(
                "An incident with this ID already exists.",
                exception.getMessage()
        );

        assertEquals(1, incidentManager.getAllIncidents().size());
    }

    @Test
    void testFindIncidentById() throws IOException {
        incidentManager.addIncident(createIncident("INC001"));

        RescueIncident foundIncident =
                incidentManager.findIncidentById("INC001");

        assertNotNull(foundIncident);
        assertEquals("INC001", foundIncident.getIncidentId());
    }

    @Test
    void testFindIncidentByInvalidId() throws IOException {
        incidentManager.addIncident(createIncident("INC001"));

        assertNull(incidentManager.findIncidentById("INC999"));
        assertNull(incidentManager.findIncidentById(null));
        assertNull(incidentManager.findIncidentById(""));
        assertNull(incidentManager.findIncidentById("   "));
    }

    @Test
    void testGenerateIncidentId() throws IOException {
        assertEquals("INC001", incidentManager.generateIncidentId());

        incidentManager.addIncident(createIncident("INC001"));

        assertEquals("INC002", incidentManager.generateIncidentId());

        incidentManager.addIncident(createIncident("INC003"));

        assertEquals("INC002", incidentManager.generateIncidentId());
    }

    @Test
    void testGetAllIncidents() throws IOException {
        incidentManager.addIncident(createIncident("INC001"));
        incidentManager.addIncident(createIncident("INC002"));

        List<RescueIncident> incidents = incidentManager.getAllIncidents();

        assertEquals(2, incidents.size());

        incidents.clear();

        assertEquals(2, incidentManager.getAllIncidents().size());
    }

    @Test
    void testFindSuitableTeams() throws IOException {
        RescueTeamManager rescueTeamManager =
                new RescueTeamManager(csvFileManager, parser);

        RescueTeam team = createRescueTeam("TEAM001");
        rescueTeamManager.addTeam(team);

        incidentManager = new IncidentManager(
                csvFileManager, parser, rescueTeamManager
        );

        RescueIncident incident = createIncident("INC001");
        incidentManager.addIncident(incident);

        List<RescueTeam> suitableTeams =
                incidentManager.findSuitableTeams("INC001");

        assertEquals(1, suitableTeams.size());
        assertEquals("TEAM001", suitableTeams.get(0).getTeamId());
    }


    @Test
    void testUpdateIncidentStatusToInProgress() throws IOException {

        RescueIncident incident = createIncident("INC001");
        incident.setStatus(IncidentStatus.ASSIGNED);

        incidentManager.addIncident(incident);

        incidentManager.updateIncidentStatus(
                "INC001",
                IncidentStatus.IN_PROGRESS
        );

        assertEquals(
                IncidentStatus.IN_PROGRESS,
                incidentManager.findIncidentById("INC001").getStatus()
        );
    }

    @Test
    void testUpdateIncidentStatusToCompleted() throws IOException {

        RescueIncident incident = createIncident("INC001");
        incident.setStatus(IncidentStatus.IN_PROGRESS);

        incidentManager.addIncident(incident);

        incidentManager.updateIncidentStatus(
                "INC001",
                IncidentStatus.COMPLETED
        );

        assertEquals(
                IncidentStatus.COMPLETED,
                incidentManager.findIncidentById("INC001").getStatus()
        );
    }

    @Test
    void testUpdateIncidentStatusWithInvalidIncidentId() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> incidentManager.updateIncidentStatus(
                        "INC999",
                        IncidentStatus.IN_PROGRESS
                )
        );

        assertEquals("Incident not found.", exception.getMessage());
    }

    @Test
    void testUpdateCompletedIncidentStatus() throws IOException {
        RescueIncident incident = createIncident("INC001");
        incident.setStatus(IncidentStatus.COMPLETED);

        incidentManager.addIncident(incident);

        assertThrows(
                IllegalStateException.class,
                () -> incidentManager.updateIncidentStatus(
                        "INC001",
                        IncidentStatus.IN_PROGRESS
                )
        );

        assertEquals(
                IncidentStatus.COMPLETED,
                incidentManager.findIncidentById("INC001").getStatus()
        );
    }

    @Test
    void testCompletingIncidentReleasesRescueTeam() throws IOException {

        RescueTeamManager rescueTeamManager =
                new RescueTeamManager(csvFileManager, parser);

        RescueTeam team = createRescueTeam("TEAM001");
        rescueTeamManager.addTeam(team);

        incidentManager = new IncidentManager(
                csvFileManager, parser, rescueTeamManager
        );

        RescueIncident incident = createIncident("INC001");
        incidentManager.addIncident(incident);


        incidentManager.assignRescueTeam("INC001", "TEAM001");

        assertEquals(1, team.getCurrentWorkload());
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());


        incidentManager.updateIncidentStatus(
                "INC001",
                IncidentStatus.IN_PROGRESS
        );


        incidentManager.updateIncidentStatus(
                "INC001",
                IncidentStatus.COMPLETED
        );

        assertEquals(0, team.getCurrentWorkload());
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());

        assertEquals(
                IncidentStatus.COMPLETED,
                incidentManager.findIncidentById("INC001").getStatus()
        );
    }

}
