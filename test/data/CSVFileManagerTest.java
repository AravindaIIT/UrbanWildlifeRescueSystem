package data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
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

        csvFileManager = new CSVFileManager(
                incidentsFile.toString(),
                rescueTeamsFile.toString(),
                teamMembersFile.toString()
        );
    }

    // -------------------- File creation tests --------------------

    @Test
    void testCreateCsvFiles() {
        assertTrue(Files.exists(incidentsFile));
        assertTrue(Files.exists(rescueTeamsFile));
        assertTrue(Files.exists(teamMembersFile));
    }

    @Test
    void testCreateCsvFilesWithHeaders() throws IOException {
        String incidentsHeader = Files.readString(incidentsFile);
        String rescueTeamsHeader = Files.readString(rescueTeamsFile);
        String teamMembersHeader = Files.readString(teamMembersFile);

        assertTrue(incidentsHeader.startsWith("incidentId"));
        assertTrue(rescueTeamsHeader.startsWith("teamId"));
        assertTrue(teamMembersHeader.startsWith("staffId"));
    }

    // -------------------- Incident CSV tests --------------------

    @Test
    void testSaveAndReadIncidentRows() throws IOException {
        List<String[]> rows = List.<String[]>of(
                new String[]{
                        "INC001", "Bird", "", "Injured", "2",
                        "Kandy", "true", "First Aid|Rescue",
                        "Test Reporter", "0771234567",
                        "RC001", "Test Coordinator", "0711234567",
                        "HIGH", "ASSIGNED", "TEAM001"
                }
        );

        csvFileManager.saveIncidentRows(rows);

        List<String[]> result = csvFileManager.readIncidentRows();

        assertEquals(1, result.size());
        assertEquals(16, result.get(0).length);
        assertEquals("INC001", result.get(0)[0]);
        assertEquals("Bird", result.get(0)[1]);
        assertEquals("Kandy", result.get(0)[5]);
        assertEquals("HIGH", result.get(0)[13]);
        assertEquals("TEAM001", result.get(0)[15]);
    }

    // -------------------- Rescue team CSV tests --------------------

    @Test
    void testSaveAndReadRescueTeamRows() throws IOException {
        List<String[]> rows = List.<String[]>of(
                new String[]{
                        "TEAM001", "Bird Rescue Team",
                        "Bird|Mammal",
                        "First Aid|Climbing",
                        "Medical Kit|Rope",
                        "AVAILABLE", "0", "3"
                }
        );

        csvFileManager.saveRescueTeamRows(rows);

        List<String[]> result = csvFileManager.readRescueTeamRows();

        assertEquals(1, result.size());
        assertEquals(8, result.get(0).length);
        assertEquals("TEAM001", result.get(0)[0]);
        assertEquals("Bird Rescue Team", result.get(0)[1]);
        assertEquals("AVAILABLE", result.get(0)[5]);
    }

    // -------------------- Team member CSV tests --------------------

    @Test
    void testSaveAndReadTeamMemberRows() throws IOException {
        List<String[]> rows = List.<String[]>of(
                new String[]{
                        "TM001", "Test Member", "0771234567", "TEAM001"
                }
        );

        csvFileManager.saveTeamMemberRows(rows);

        List<String[]> result = csvFileManager.readTeamMemberRows();

        assertEquals(1, result.size());
        assertEquals(4, result.get(0).length);
        assertEquals("TM001", result.get(0)[0]);
        assertEquals("Test Member", result.get(0)[1]);
        assertEquals("TEAM001", result.get(0)[3]);
    }

    // -------------------- CSV value escaping test --------------------

    @Test
    void testSaveAndReadValuesContainingCommasAndQuotes()
            throws IOException {

        List<String[]> rows = List.<String[]>of(
                new String[]{
                        "INC001", "Bird", "", "Injured",
                        "2", "Kandy, Sri Lanka", "true",
                        "First Aid", "Test \"Reporter\"", "0771234567",
                        "", "", "", "HIGH", "PENDING_ASSIGNMENT", ""
                }
        );

        csvFileManager.saveIncidentRows(rows);

        List<String[]> result = csvFileManager.readIncidentRows();

        assertEquals(1, result.size());
        assertEquals("Kandy, Sri Lanka", result.get(0)[5]);
        assertEquals("Test \"Reporter\"", result.get(0)[8]);
    }

    // -------------------- Empty file test --------------------

    @Test
    void testReadEmptyCsvFiles() throws IOException {
        assertTrue(csvFileManager.readIncidentRows().isEmpty());
        assertTrue(csvFileManager.readRescueTeamRows().isEmpty());
        assertTrue(csvFileManager.readTeamMemberRows().isEmpty());
    }

    // -------------------- Corrupted CSV test --------------------

    @Test
    void testReadCorruptedCsvFile() throws IOException {
        Files.writeString(
                incidentsFile,
                "incidentId,animalType\nINC001,Bird\n"
        );

        IOException exception = assertThrows(
                IOException.class,
                () -> csvFileManager.readIncidentRows()
        );

        System.out.println("Exception message: " + exception.getMessage());

        assertTrue(exception.getMessage().contains("Invalid CSV file"));
        assertTrue(exception.getMessage().contains("line 2"));

        // The original corrupted file should be backed up.
        try (var files = Files.list(tempDirectory)) {
            assertTrue(
                    files.anyMatch(path ->
                            path.getFileName().toString()
                                    .contains("_corrupted_")
                    )
            );
        }

        // A new CSV file with its header should be created.
        assertTrue(Files.exists(incidentsFile));
        assertTrue(
                Files.readString(incidentsFile).startsWith("incidentId")
        );
    }
}
