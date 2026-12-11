package service;

import model.Animal;
import model.AquaticAnimal;
import model.Bird;
import model.IncidentPriority;
import model.IncidentStatus;
import model.Mammal;
import model.OrganisationStaff;
import model.Reptile;
import model.RescueCoordinator;
import model.RescueIncident;
import model.User;
import parser.Parser;
import data.CSVFileManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class IncidentManager {

    private List<RescueIncident> incidents;
    private CSVFileManager csvFileManager;
    private Parser parser;

    public IncidentManager(CSVFileManager csvFileManager, Parser parser) {
        this.incidents = new ArrayList<>();
        this.csvFileManager = csvFileManager;
        this.parser = parser;
    }

    // Load incidents from csv
    public void loadIncidents() throws IOException {

        incidents.clear();

        List<String[]> rows = csvFileManager.readIncidentRows();

        for (String[] row : rows) {
            RescueIncident incident = parser.parseIncident(row);

            if (findIncidentById(incident.getIncidentId()) != null) {
                throw new IllegalArgumentException(
                        "Duplicate incident ID found: " + incident.getIncidentId()
                );
            }

            incidents.add(incident);
        }
    }

    public List<RescueIncident> getAllIncidents() {
        return new ArrayList<>(incidents);
    }

    // Incident finder
    public RescueIncident findIncidentById(String incidentId) {

        if (incidentId == null || incidentId.trim().isEmpty()) {
            return null;
        }

        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equalsIgnoreCase(incidentId.trim())) {
                return incident;
            }
        }
        return null;
    }

    //generate the incident ID
    public String generateIncidentId() {
        int nextNumber = 1;

        while (true) {
            String incidentId = String.format("INC%03d", nextNumber);

            if (findIncidentById(incidentId) == null) {
                return incidentId;
            }
            nextNumber++;
        }
    }

    //add incident
    public void addIncident(RescueIncident incident) throws IOException {

        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        if (findIncidentById(incident.getIncidentId()) != null) {
            throw new IllegalArgumentException(
                    "An incident with this ID already exists."
            );
        }
        incidents.add(incident);

        try {
            saveIncidents();
        } catch (IOException e) {
            incidents.remove(incident);
            throw e;
        }
    }


    // Save incident
    public void saveIncidents() throws IOException {

        List<String[]> rows = new ArrayList<>();

        for (RescueIncident incident : incidents) {

            String[] row = new String[16];

            Animal animal = incident.getAnimal();

            String animalType;
            String animalCategory = "";

            if (animal instanceof AquaticAnimal) {
                animalType = "Aquatic Animal";
                animalCategory = ((AquaticAnimal) animal).getAnimalCategory();

            } else if (animal instanceof Bird) {
                animalType = "Bird";

            } else if (animal instanceof Mammal) {
                animalType = "Mammal";

            } else if (animal instanceof Reptile) {
                animalType = "Reptile";

            } else {
                throw new IllegalArgumentException(
                        "Unsupported animal type."
                );
            }

            User reporter = incident.getReporter();
            OrganisationStaff recordedBy = incident.getRecordedBy();

            row[0] = incident.getIncidentId();
            row[1] = animalType;
            row[2] = animalCategory;
            row[3] = animal.getCondition();
            row[4] = String.valueOf(animal.getNumberOfAnimals());
            row[5] = incident.getLocation();
            row[6] = String.valueOf(incident.isImmediateDanger());

            row[7] = String.join(
                    "|",
                    incident.getSpecialRequirements()
            );

            row[8] = reporter.getName();
            row[9] = reporter.getContactNumber();

            if (recordedBy == null) {
                row[10] = "";
                row[11] = "";
                row[12] = "";
            } else {
                row[10] = recordedBy.getStaffId();
                row[11] = recordedBy.getName();
                row[12] = recordedBy.getContactNumber();
            }

            row[13] = incident.getPriority().name();
            row[14] = incident.getStatus().name();

            String assignedTeamId = incident.getAssignedTeamId();

            if (assignedTeamId == null) {
                row[15] = "";
            } else {
                row[15] = assignedTeamId;
            }

            rows.add(row);
        }
        csvFileManager.saveIncidentRows(rows);
    }
}
