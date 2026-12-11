package data;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CSVFileManager {

    private static final String INCIDENTS_FILE = "data/incidents.csv";
    private static final String RESCUE_TEAMS_FILE = "data/rescue_teams.csv";
    private static final String TEAM_MEMBERS_FILE = "data/team_members.csv";

    private static final String INCIDENTS_HEADER =
            "incidentId,animalType, animalCategory, animalCondition, numberOfAnimals, location, immediateDanger," +
            "specialRequirements, reporterName, reporterContact, recordedByStaffId, recordedByName, recordedByContact," +
            "priority,status,assignedTeamId";

    private static final String RESCUE_TEAMS_HEADER =
            "teamId, teamName, supportedAnimalTypes, rescueSkills, availableEquipment, status, currentWorkload," +
            "maxSimultaneousIncidents";

    private static final String TEAM_MEMBERS_HEADER =
            "staffId,name,contactNumber,teamId";


    public CSVFileManager() throws IOException {
        createFileIfNotExists(INCIDENTS_FILE, INCIDENTS_HEADER);
        createFileIfNotExists(RESCUE_TEAMS_FILE, RESCUE_TEAMS_HEADER);
        createFileIfNotExists(TEAM_MEMBERS_FILE, TEAM_MEMBERS_HEADER);
    }


    // Creates new CSV files
    private void createFileIfNotExists(String fileName, String header)
            throws IOException {

        File file = new File(fileName);
        File parentFolder = file.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {
            parentFolder.mkdirs();
        }

        if (!file.exists()) {

            try (FileWriter writer = new FileWriter(file)) {
                writer.write(header);
                writer.write(System.lineSeparator());
            }
        }
    }


    // Reads incident records
    public List<String[]> readIncidentRows() throws IOException {
        return readCsvRows(INCIDENTS_FILE);
    }


    // Reads rescue team records
    public List<String[]> readRescueTeamRows() throws IOException {
        return readCsvRows(RESCUE_TEAMS_FILE);
    }


    // Reads team member records
    public List<String[]> readTeamMemberRows() throws IOException {
        return readCsvRows(TEAM_MEMBERS_FILE);
    }


    // Reads records from a csv
    private List<String[]> readCsvRows(String fileName)
            throws IOException {

        List<String[]> rows = new ArrayList<>();

        File file = new File(fileName);

        if (!file.exists()) {
            return rows;
        }

        try (Scanner scanner = new Scanner(file)) {

            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }

            while (scanner.hasNextLine()) {

                String line = scanner.nextLine();

                if (!line.trim().isEmpty()) {

                    String[] values = parseCsvLine(line);

                    rows.add(values);
                }
            }
        }

        return rows;
    }


    // handle unsupported breakers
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
                    "Invalid CSV record: quotation marks are not closed."
            );
        }

        values.add(currentValue.toString());

        return values.toArray(new String[0]);
    }


    // Saves all incident records
    public void saveIncidentRows(List<String[]> rows)
            throws IOException {

        rewriteCsvFile(INCIDENTS_FILE, INCIDENTS_HEADER, rows);
    }


    // Saves all rescue team records
    public void saveRescueTeamRows(List<String[]> rows)
            throws IOException {

        rewriteCsvFile(RESCUE_TEAMS_FILE, RESCUE_TEAMS_HEADER, rows);
    }


    // Saves all team member records
    public void saveTeamMemberRows(List<String[]> rows)
            throws IOException {

        rewriteCsvFile(TEAM_MEMBERS_FILE, TEAM_MEMBERS_HEADER, rows);
    }


    // Rewrites the complete CSV file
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

                // Write the header
                writer.write(header);
                writer.write(System.lineSeparator());

                // Write all records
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

            // Replace the original file with the temporary file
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


    // Escapes values containing special CSV characters
    private String escapeCsvValue(String value) {

        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {

            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}
