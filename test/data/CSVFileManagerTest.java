package data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CSVFileManagerTest {

    @TempDir
    Path tempDirectory;

    private CSVFileManager csvFileManager;

    private Path incidentsFile;
    private Path rescueTeamsFile;
    private Path teamMembersFile;

    @BeforeEach
    void setUp() throws IOException {
        incidentsFile = tempDirectory.resolve("incidents.csv");
        rescueTeamsFile = tempDirectory.resolve("rescue_teams.csv");
        teamMembersFile = tempDirectory.resolve("team_members.csv");

        csvFileManager = new CSVFileManager(incidentsFile.toString(), rescueTeamsFile.toString(), teamMembersFile.toString());
    }

    // File creation

    @Test
    void testCreateCsvFilesAndReadEmptyFiles() throws IOException {
        assertTrue(Files.exists(incidentsFile));
        assertTrue(Files.exists(rescueTeamsFile));
        assertTrue(Files.exists(teamMembersFile));

        assertTrue(Files.readString(incidentsFile).startsWith("incidentId"));
        assertTrue(Files.readString(rescueTeamsFile).startsWith("teamId"));
        assertTrue(Files.readString(teamMembersFile).startsWith("staffId"));

        assertTrue(csvFileManager.readIncidentRows().isEmpty());
        assertTrue(csvFileManager.readRescueTeamRows().isEmpty());
        assertTrue(csvFileManager.readTeamMemberRows().isEmpty());
    }

    // Incident CSV tests

    @Test
    void testSaveAndReadCsvRows() throws IOException {

        List<String[]> incidentRows = List.<String[]>of(new String[]{"INC001", "Bird", "", "Injured", "2", "Kandy", "true", "First Aid|Rescue", "Test Reporter", "0771234567", "RC001", "Test Coordinator", "0711234567", "HIGH", "ASSIGNED", "TEAM001"});

        List<String[]> rescueTeamRows = List.<String[]>of(new String[]{"TEAM001", "Bird Rescue Team", "Bird|Mammal", "First Aid|Climbing", "Medical Kit|Rope", "AVAILABLE", "0", "3"});

        List<String[]> teamMemberRows = List.<String[]>of(new String[]{"TM001", "Test Member", "0771234567", "TEAM001"});

        csvFileManager.saveIncidentRows(incidentRows);
        csvFileManager.saveRescueTeamRows(rescueTeamRows);
        csvFileManager.saveTeamMemberRows(teamMemberRows);

        List<String[]> incidents = csvFileManager.readIncidentRows();
        List<String[]> teams = csvFileManager.readRescueTeamRows();
        List<String[]> members = csvFileManager.readTeamMemberRows();

        assertEquals(1, incidents.size());
        assertEquals(16, incidents.get(0).length);
        assertEquals("INC001", incidents.get(0)[0]);
        assertEquals("Bird", incidents.get(0)[1]);
        assertEquals("Kandy", incidents.get(0)[5]);
        assertEquals("HIGH", incidents.get(0)[13]);
        assertEquals("TEAM001", incidents.get(0)[15]);

        assertEquals(1, teams.size());
        assertEquals(8, teams.get(0).length);
        assertEquals("TEAM001", teams.get(0)[0]);
        assertEquals("Bird Rescue Team", teams.get(0)[1]);
        assertEquals("AVAILABLE", teams.get(0)[5]);

        assertEquals(1, members.size());
        assertEquals(4, members.get(0).length);
        assertEquals("TM001", members.get(0)[0]);
        assertEquals("Test Member", members.get(0)[1]);
        assertEquals("TEAM001", members.get(0)[3]);
    }

    // handle extra brakers
    @Test
    void testSaveAndReadValuesContainingCommasAndQuotes() throws IOException {

        List<String[]> rows = List.<String[]>of(new String[]{"INC001", "Bird", "", "Injured", "2", "Kandy, Sri Lanka", "true", "First Aid", "Test \"Reporter\"", "0771234567", "", "", "", "HIGH", "PENDING_ASSIGNMENT", ""});

        csvFileManager.saveIncidentRows(rows);

        List<String[]> result = csvFileManager.readIncidentRows();

        assertEquals(1, result.size());
        assertEquals("Kandy, Sri Lanka", result.get(0)[5]);
        assertEquals("Test \"Reporter\"", result.get(0)[8]);
    }

    // corrupted csv
    @Test
    void testReadCorruptedCsvFile() throws IOException {

        Files.writeString(incidentsFile, "incidentId,animalType\nINC001,Bird\n");

        IOException exception = assertThrows(IOException.class, () -> csvFileManager.readIncidentRows());

        assertTrue(exception.getMessage().contains("Invalid CSV file"));
        assertTrue(exception.getMessage().contains("line 2"));

        try (var files = Files.list(tempDirectory)) {
            assertTrue(files.anyMatch(path -> path.getFileName().toString().contains("_corrupted_")));
        }

        //new CSV file with its header
        assertTrue(Files.exists(incidentsFile));
        assertTrue(Files.readString(incidentsFile).startsWith("incidentId"));
    }
}
