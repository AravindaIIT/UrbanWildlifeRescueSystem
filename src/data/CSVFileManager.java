package data;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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

    public CSVFileManager(String incidentsFile, String rescueTeamsFile, String teamMembersFile) throws IOException {
        this.incidentsFile = incidentsFile;
        this.rescueTeamsFile = rescueTeamsFile;
        this.teamMembersFile = teamMembersFile;

        createFileIfNotExists(incidentsFile, INCIDENTS_HEADER);
        createFileIfNotExists(rescueTeamsFile, RESCUE_TEAMS_HEADER);
        createFileIfNotExists(teamMembersFile, TEAM_MEMBERS_HEADER);
    }

    private void createFileIfNotExists(String fileName, String header)
            throws IOException {

        File file = new File(fileName);
        File parentFolder = file.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {
            if (!parentFolder.mkdirs()) {
                throw new IOException("Could not create folder: " + parentFolder);
            }
        }

        if (!file.exists()) {
            writeNewCsvFile(file, header);
        }
    }

    private void writeNewCsvFile(File file, String header)
            throws IOException {

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(header);
            writer.write(System.lineSeparator());
        }
    }

    public List<String[]> readIncidentRows() throws IOException {
        return readCsvRows(
                incidentsFile,
                INCIDENTS_HEADER,
                INCIDENT_COLUMNS
        );
    }

    public List<String[]> readRescueTeamRows() throws IOException {
        return readCsvRows(
                rescueTeamsFile,
                RESCUE_TEAMS_HEADER,
                RESCUE_TEAM_COLUMNS
        );
    }

    public List<String[]> readTeamMemberRows() throws IOException {
        return readCsvRows(
                teamMembersFile,
                TEAM_MEMBERS_HEADER,
                TEAM_MEMBER_COLUMNS
        );
    }


    private List<String[]> readCsvRows(
            String fileName,
            String header,
            int expectedColumns) throws IOException {

        List<String[]> rows = new ArrayList<>();
        File file = new File(fileName);

        if (!file.exists()) {
            return rows;
        }

        int lineNumber = 1;
        String errorMessage = null;
        Exception parsingException = null;

        try (Scanner scanner = new Scanner(file)) {

            // Skip the header
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }

            while (scanner.hasNextLine()) {

                String line = scanner.nextLine();
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    String[] values = parseCsvLine(line);

                    if (values.length != expectedColumns) {
                        throw new IllegalArgumentException(
                                "Expected " + expectedColumns +
                                        " columns but found " + values.length
                        );
                    }

                    rows.add(values);

                } catch (IllegalArgumentException e) {
                    errorMessage = "Invalid CSV file: " + fileName +
                            ". Problem on line " + lineNumber +
                            ". The original file was preserved and a new file was created.";
                    parsingException = e;
                    break;
                }
            }
        }

        // The Scanner is now closed, so the file can safely be moved.
        if (errorMessage != null) {

            preserveCorruptedFile(file, header);

            throw new IOException(errorMessage, parsingException);
        }

        return rows;
    }


    private void preserveCorruptedFile(File file, String header)
            throws IOException {

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
        );

        String originalName = file.getName();
        String backupName = originalName.replace(
                ".csv",
                "_corrupted_" + timestamp + ".csv"
        );

        File backupFile = new File(file.getParentFile(), backupName);

        Files.move(
                file.toPath(),
                backupFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING
        );

        writeNewCsvFile(file, header);

        System.out.println();
        System.out.println("WARNING: A corrupted CSV file was detected.");
        System.out.println("Original file preserved as: " + backupFile.getPath());
        System.out.println("A new CSV file has been created: " + file.getPath());
        System.out.println();
    }

    private String[] parseCsvLine(String line) {

        List<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char character = line.charAt(i);

            if (character == '"') {

                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    currentValue.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (character == ',' && !insideQuotes) {

                values.add(currentValue.toString());
                currentValue.setLength(0);

            } else {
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

    public void saveIncidentRows(List<String[]> rows)
            throws IOException {

        rewriteCsvFile(incidentsFile, INCIDENTS_HEADER, rows);
    }

    public void saveRescueTeamRows(List<String[]> rows)
            throws IOException {

        rewriteCsvFile(rescueTeamsFile, RESCUE_TEAMS_HEADER, rows);
    }

    public void saveTeamMemberRows(List<String[]> rows)
            throws IOException {

        rewriteCsvFile(teamMembersFile, TEAM_MEMBERS_HEADER, rows);
    }

    private void rewriteCsvFile(
            String fileName,
            String header,
            List<String[]> rows) throws IOException {

        File file = new File(fileName);
        File parentFolder = file.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {
            if (!parentFolder.mkdirs()) {
                throw new IOException(
                        "Could not create folder: " + parentFolder
                );
            }
        }

        File temporaryFile = new File(fileName + ".tmp");

        try {

            try (FileWriter writer = new FileWriter(temporaryFile)) {

                writer.write(header);
                writer.write(System.lineSeparator());

                for (String[] row : rows) {

                    for (int i = 0; i < row.length; i++) {

                        if (row[i] != null) {
                            writer.write(escapeCsvValue(row[i]));
                        }

                        if (i < row.length - 1) {
                            writer.write(",");
                        }
                    }
                    writer.write(System.lineSeparator());
                }
            }

            try {
                Files.move(
                        temporaryFile.toPath(),
                        file.toPath(),
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (IOException e) {
                Files.move(
                        temporaryFile.toPath(),
                        file.toPath(),
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {

            if (temporaryFile.exists()) {
                temporaryFile.delete();
            }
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