package data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CSVFileManager {

    private final String incidentsFile;
    private final String rescueTeamsFile;
    private final String teamMembersFile;

    private static final String INCIDENTS_HEADER =
            "incidentId, animalType, animalCategory, animalCondition, numberOfAnimals, location, immediateDanger," +
                    "specialRequirements, reporterName, reporterContact, recordedByStaffId, recordedByName," +
                    "recordedByContact, priority, status, assignedTeamId";

    private static final String RESCUE_TEAMS_HEADER =
            "teamId, teamName, supportedAnimalTypes, rescueSkills, availableEquipment, status, currentWorkload," +
                    "maxSimultaneousIncidents";

    private static final String TEAM_MEMBERS_HEADER =
            "staffId,name,contactNumber,teamId";

    private static final int INCIDENT_COLUMNS = 16;
    private static final int RESCUE_TEAM_COLUMNS = 8;
    private static final int TEAM_MEMBER_COLUMNS = 4;

    public CSVFileManager() throws IOException {
        this("data/incidents.csv", "data/rescue_teams.csv", "data/team_members.csv");
    }

    public CSVFileManager(String incidentsFile, String rescueTeamsFile, String teamMembersFile)
            throws IOException {

        this.incidentsFile = incidentsFile;
        this.rescueTeamsFile = rescueTeamsFile;
        this.teamMembersFile = teamMembersFile;

        createFileIfNotExists(incidentsFile, INCIDENTS_HEADER);
        createFileIfNotExists(rescueTeamsFile, RESCUE_TEAMS_HEADER);
        createFileIfNotExists(teamMembersFile, TEAM_MEMBERS_HEADER);
    }

    private void createFileIfNotExists(String fileName, String header)
            throws IOException {

        Path filePath = Path.of(fileName);
        Path parentFolder = filePath.getParent();

        if (parentFolder != null) {
            Files.createDirectories(parentFolder);
        }

        if (Files.notExists(filePath)) {
            writeNewCsvFile(filePath, header);
        }
    }

    private void writeNewCsvFile(Path file, String header)
            throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                file,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE)) {

            writer.write(header);
            writer.newLine();
        }
    }

    public List<String[]> readIncidentRows() throws IOException {
        return readCsvRows(incidentsFile, INCIDENT_COLUMNS);
    }

    public List<String[]> readRescueTeamRows() throws IOException {
        return readCsvRows(rescueTeamsFile, RESCUE_TEAM_COLUMNS);
    }

    public List<String[]> readTeamMemberRows() throws IOException {
        return readCsvRows(teamMembersFile, TEAM_MEMBER_COLUMNS);
    }

    private List<String[]> readCsvRows(String fileName, int expectedColumns)
            throws IOException {

        List<String[]> rows = new ArrayList<>();
        Path file = Path.of(fileName);

        if (Files.notExists(file)) {
            return rows;
        }

        int lineNumber = 1;
        StringBuilder record = new StringBuilder();
        int recordStartLine = 2;
        boolean insideQuotes = false;

        try (BufferedReader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            if (reader.readLine() == null) {
                return rows;
            }

            String line;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (record.isEmpty()) {
                    recordStartLine = lineNumber;
                } else {
                    record.append('\n');
                }

                record.append(line);

                insideQuotes = hasUnclosedQuotes(record.toString());

                if (insideQuotes) {
                    continue;
                }

                if (record.toString().trim().isEmpty()) {
                    record.setLength(0);
                    continue;
                }

                try {
                    String[] values = parseCsvLine(record.toString());

                    if (values.length != expectedColumns) {
                        throw new IllegalArgumentException(
                                "Expected " + expectedColumns +
                                        " columns but found " + values.length
                        );
                    }

                    rows.add(values);

                } catch (IllegalArgumentException e) {
                    throw new IOException(
                            "Invalid CSV file: " + fileName +
                                    ". Problem starting on line " + recordStartLine +
                                    ". The original file was preserved and a new file was created.",
                            e
                    );
                }

                record.setLength(0);
            }

            if (insideQuotes) {
                throw new IOException(
                        "Invalid CSV file: " + fileName +
                                ". Quotation marks were not closed on the record starting on line " +
                                recordStartLine +
                                ". The original file was preserved and a new file was created."
                );
            }

        } catch (IOException e) {

            if (e.getMessage() != null &&
                    e.getMessage().startsWith("Invalid CSV file:")) {

                preserveCorruptedFile(file, fileName.equals(incidentsFile)
                        ? INCIDENTS_HEADER
                        : fileName.equals(rescueTeamsFile)
                          ? RESCUE_TEAMS_HEADER
                          : TEAM_MEMBERS_HEADER);

            }

            throw e;
        }

        return rows;
    }

    private void preserveCorruptedFile(Path file, String header)
            throws IOException {

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")
        );

        String originalName = file.getFileName().toString();

        String backupName = originalName.replaceFirst(
                "\\.csv$",
                "_corrupted_" + timestamp + ".csv"
        );

        Path backupFile = file.resolveSibling(backupName);

        Files.move(file, backupFile);

        writeNewCsvFile(file, header);

        System.out.println();
        System.out.println("WARNING: A corrupted CSV file was detected.");
        System.out.println("Original file preserved as: " + backupFile);
        System.out.println("A new CSV file has been created: " + file);
        System.out.println();
    }

    private boolean hasUnclosedQuotes(String line) {

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            if (line.charAt(i) == '"') {

                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }
            }
        }

        return insideQuotes;
    }

    private String[] parseCsvLine(String line) {

        List<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();

        boolean insideQuotes = false;
        boolean quoteClosed = false;

        for (int i = 0; i < line.length(); i++) {

            char character = line.charAt(i);

            if (character == '"') {

                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    currentValue.append('"');
                    i++;

                } else if (insideQuotes) {

                    insideQuotes = false;
                    quoteClosed = true;

                } else if (currentValue.isEmpty() && !quoteClosed) {

                    insideQuotes = true;

                } else {
                    throw new IllegalArgumentException(
                            "Unexpected quotation mark."
                    );
                }

            } else if (character == ',' && !insideQuotes) {

                values.add(currentValue.toString());
                currentValue.setLength(0);
                quoteClosed = false;

            } else {

                if (quoteClosed) {
                    throw new IllegalArgumentException(
                            "Unexpected character after closing quotation mark."
                    );
                }

                currentValue.append(character);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException(
                    "Quotation marks are not closed."
            );
        }

        values.add(currentValue.toString());

        return values.toArray(new String[0]);
    }

    public void saveIncidentRows(List<String[]> rows) throws IOException {
        rewriteCsvFile(incidentsFile, INCIDENTS_HEADER, rows, INCIDENT_COLUMNS);
    }

    public void saveRescueTeamRows(List<String[]> rows) throws IOException {
        rewriteCsvFile(rescueTeamsFile, RESCUE_TEAMS_HEADER, rows, RESCUE_TEAM_COLUMNS);
    }

    public void saveTeamMemberRows(List<String[]> rows) throws IOException {
        rewriteCsvFile(teamMembersFile, TEAM_MEMBERS_HEADER, rows, TEAM_MEMBER_COLUMNS);
    }

    private void rewriteCsvFile(
            String fileName,
            String header,
            List<String[]> rows,
            int expectedColumns) throws IOException {

        if (rows == null) {
            throw new IllegalArgumentException("Rows cannot be null.");
        }

        for (String[] row : rows) {

            if (row == null || row.length != expectedColumns) {
                throw new IllegalArgumentException(
                        "Each row must contain exactly " + expectedColumns + " columns."
                );
            }
        }

        Path file = Path.of(fileName);
        Path parentFolder = file.toAbsolutePath().getParent();

        Files.createDirectories(parentFolder);

        Path temporaryFile = Files.createTempFile(
                parentFolder,
                file.getFileName().toString(),
                ".tmp"
        );

        try {

            try (BufferedWriter writer = Files.newBufferedWriter(
                    temporaryFile, StandardCharsets.UTF_8)) {

                writer.write(header);
                writer.newLine();

                for (String[] row : rows) {

                    for (int i = 0; i < row.length; i++) {

                        if (row[i] != null) {
                            writer.write(escapeCsvValue(row[i]));
                        }

                        if (i < row.length - 1) {
                            writer.write(",");
                        }
                    }

                    writer.newLine();
                }
            }

            try {
                Files.move(
                        temporaryFile,
                        file,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        temporaryFile,
                        file,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private String escapeCsvValue(String value) {

        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {

            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}
