package data;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CSVFileManager {

    private static final String INCIDENTS_FILE = "data/incidents.csv";
    private static final String RESCUE_TEAMS_FILE = "data/rescue_teams.csv";
    private static final String TEAM_MEMBERS_FILE = "data/team_members.csv";

    private static final String INCIDENTS_HEADER =
            "incidentId, animalType, animalCategory, animalCondition, numberOfAnimals, location, immediateDanger, " +
            "specialRequirements, reporterName, reporterContact, recordedByStaffId, recordedByName, " +
            "recordedByContact, priority, status, assignedTeamId";

    private static final String RESCUE_TEAMS_HEADER =
            "teamId, teamName, supportedAnimalTypes, rescueSkills, availableEquipment, status, currentWorkload, " +
            "maxSimultaneousIncidents";

    private static final String TEAM_MEMBERS_HEADER =
            "staffId, name, contactNumber, teamId";

    public CSVFileManager() throws IOException {
        createFileIfNotExists(INCIDENTS_FILE, INCIDENTS_HEADER);
        createFileIfNotExists(RESCUE_TEAMS_FILE, RESCUE_TEAMS_HEADER);
        createFileIfNotExists(TEAM_MEMBERS_FILE, TEAM_MEMBERS_HEADER);
    }

    // Create a csv file if it does not exist - use at the save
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
            }
        }
    }

    // Read incident records
    public List<String[]> readIncidentRows() throws IOException {
        return readCsvRows(INCIDENTS_FILE);
    }

    // Read rescue team records
    public List<String[]> readRescueTeamRows() throws IOException {
        return readCsvRows(RESCUE_TEAMS_FILE);
    }

    // Read team member records
    public List<String[]> readTeamMemberRows() throws IOException {
        return readCsvRows(TEAM_MEMBERS_FILE);
    }

    // Read records in the csv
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
                    String[] values = line.split(",", -1);
                    rows.add(values);
                }
            }
        }

        return rows;
    }

    // Add a new record to a CSV file
    private void appendCsvRow(String fileName, String[] values)
            throws IOException {

        File file = new File(fileName);

        try (FileWriter writer = new FileWriter(file, true)) {

            if (file.length() > 0) {
                writer.write(System.lineSeparator());
            }

            for (int i = 0; i < values.length; i++) {

                if (values[i] != null) {
                    writer.write(values[i]);
                }

                if (i < values.length - 1) {
                    writer.write(",");
                }
            }
        }
    }

    // Save a new incident
    public void saveIncident(String[] values) throws IOException {
        appendCsvRow(INCIDENTS_FILE, values);
    }

    // Save a new rescue team
    public void saveRescueTeam(String[] values) throws IOException {
        appendCsvRow(RESCUE_TEAMS_FILE, values);
    }

    // Save a new team member
    public void saveTeamMember(String[] values) throws IOException {
        appendCsvRow(TEAM_MEMBERS_FILE, values);
    }
}