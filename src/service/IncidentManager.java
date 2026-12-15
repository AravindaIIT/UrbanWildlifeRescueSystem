package service;

import model.Animal;
import model.AquaticAnimal;
import model.Bird;
import model.IncidentPriority;
import model.IncidentStatus;
import model.Mammal;
import model.OrganisationStaff;
import model.Reptile;
import model.RescueTeam;
import model.RescueIncident;
import model.User;
import model.TeamStatus;
import parser.Parser;
import data.CSVFileManager;
import util.SearchUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class IncidentManager {

    private List<RescueIncident> incidents;
    private CSVFileManager csvFileManager;
    private Parser parser;
    private RescueTeamManager rescueTeamManager;

    private IncidentPriorityCalculator priorityCalculator;
    private TeamMatchingService teamMatchingService;

    public IncidentManager(CSVFileManager csvFileManager, Parser parser) {
        this.incidents = new ArrayList<>();
        this.csvFileManager = csvFileManager;
        this.parser = parser;

        this.priorityCalculator = new IncidentPriorityCalculator();
        this.teamMatchingService = new TeamMatchingService();
    }

    public IncidentManager(CSVFileManager csvFileManager, Parser parser,
                           RescueTeamManager rescueTeamManager) {

        this(csvFileManager, parser);

        if (rescueTeamManager == null) {
            throw new IllegalArgumentException("RescueTeamManager cannot be null.");
        }

        this.rescueTeamManager = rescueTeamManager;
    }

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

    public IncidentPriority assessIncidentPriority(String incidentId) throws IOException {

        RescueIncident incident = findIncidentById(incidentId);

        if (incident == null) {
            throw new IllegalArgumentException("Incident not found.");
        }

        IncidentPriority previousPriority = incident.getPriority();

        priorityCalculator.assessIncident(incident);

        try {
            saveIncidents();
        } catch (IOException e) {
            incident.setPriority(previousPriority);
            throw e;
        }

        return incident.getPriority();
    }

    public List<RescueTeam> findSuitableTeams(String incidentId) {

        if (rescueTeamManager == null) {
            throw new IllegalStateException(
                    "RescueTeamManager has not been initialised."
            );
        }

        RescueIncident incident = findIncidentById(incidentId);

        if (incident == null) {
            throw new IllegalArgumentException("Incident not found.");
        }

        return teamMatchingService.findSuitableTeams(
                incident,
                rescueTeamManager.getAllTeams()
        );
    }

    public void assignRescueTeam(String incidentId, String teamId) throws IOException {

        if (rescueTeamManager == null) {
            throw new IllegalStateException(
                    "RescueTeamManager has not been initialised."
            );
        }

        RescueIncident incident = findIncidentById(incidentId);

        if (incident == null) {
            throw new IllegalArgumentException("Incident not found.");
        }

        if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            throw new IllegalStateException(
                    "Only incidents pending assignment can be assigned."
            );
        }

        List<RescueTeam> suitableTeams = findSuitableTeams(incidentId);

        RescueTeam selectedTeam = SearchUtil.binarySearchRescueTeamById(
                suitableTeams,
                teamId
        );

        if (selectedTeam == null) {
            throw new IllegalArgumentException(
                    "The selected rescue team is not suitable for this incident."
            );
        }

        int previousWorkload = selectedTeam.getCurrentWorkload();
        TeamStatus previousTeamStatus = selectedTeam.getStatus();

        try {
            incident.setAssignedTeamId(selectedTeam.getTeamId());
            incident.setStatus(IncidentStatus.ASSIGNED);

            selectedTeam.setCurrentWorkload(previousWorkload + 1);
            selectedTeam.setStatus(TeamStatus.ASSIGNED);

            saveIncidents();
            rescueTeamManager.saveTeams();

        } catch (IOException | RuntimeException e) {

            incident.setAssignedTeamId(null);
            incident.setStatus(IncidentStatus.PENDING_ASSIGNMENT);

            selectedTeam.setCurrentWorkload(previousWorkload);
            selectedTeam.setStatus(previousTeamStatus);

            throw e;
        }
    }

    public List<RescueIncident> getIncidentsByTeamId(String teamId) {

        if (teamId == null || teamId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Team ID cannot be empty."
            );
        }

        List<RescueIncident> assignedIncidents = new ArrayList<>();

        for (RescueIncident incident : incidents) {
            if (incident.getAssignedTeamId() != null
                    && incident.getAssignedTeamId().equalsIgnoreCase(teamId.trim())) {
                assignedIncidents.add(incident);
            }
        }

        return assignedIncidents;
    }

    public void updateIncidentStatus(
            String incidentId,
            IncidentStatus newStatus) throws IOException {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Incident status cannot be null."
            );
        }

        RescueIncident incident = findIncidentById(incidentId);

        if (incident == null) {
            throw new IllegalArgumentException("Incident not found.");
        }

        IncidentStatus previousStatus = incident.getStatus();

        if (previousStatus == IncidentStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Completed incidents cannot be updated."
            );
        }

        if (newStatus == IncidentStatus.PENDING_ASSIGNMENT) {
            throw new IllegalArgumentException(
                    "An incident cannot be returned to pending assignment."
            );
        }

        if (previousStatus == IncidentStatus.PENDING_ASSIGNMENT
                && newStatus != IncidentStatus.ASSIGNED) {

            throw new IllegalStateException(
                    "A rescue team must be assigned before starting the rescue."
            );
        }

        if (previousStatus == IncidentStatus.ASSIGNED
                && newStatus != IncidentStatus.IN_PROGRESS
                && newStatus != IncidentStatus.COMPLETED) {

            throw new IllegalStateException(
                    "An assigned incident can only move to IN_PROGRESS or COMPLETED."
            );
        }

        if (previousStatus == IncidentStatus.IN_PROGRESS
                && newStatus != IncidentStatus.COMPLETED) {

            throw new IllegalStateException(
                    "An incident in progress can only move to COMPLETED."
            );
        }

        RescueTeam assignedTeam = null;
        int previousWorkload = 0;
        TeamStatus previousTeamStatus = null;

        if (newStatus == IncidentStatus.COMPLETED
                && incident.getAssignedTeamId() != null) {

            if (rescueTeamManager == null) {
                throw new IllegalStateException(
                        "RescueTeamManager has not been initialised."
                );
            }

            assignedTeam = rescueTeamManager.findTeamById(
                    incident.getAssignedTeamId()
            );

            if (assignedTeam == null) {
                throw new IllegalStateException(
                        "Assigned rescue team could not be found."
                );
            }

            previousWorkload = assignedTeam.getCurrentWorkload();
            previousTeamStatus = assignedTeam.getStatus();
        }

        try {
            incident.setStatus(newStatus);

            if (assignedTeam != null) {

                assignedTeam.setCurrentWorkload(
                        Math.max(0, previousWorkload - 1)
                );

                if (assignedTeam.getCurrentWorkload() == 0) {
                    assignedTeam.setStatus(TeamStatus.AVAILABLE);
                }
            }

            saveIncidents();

            if (assignedTeam != null) {
                rescueTeamManager.saveTeams();
            }

        } catch (IOException | RuntimeException e) {

            incident.setStatus(previousStatus);

            if (assignedTeam != null) {
                assignedTeam.setCurrentWorkload(previousWorkload);
                assignedTeam.setStatus(previousTeamStatus);
            }

            throw e;
        }
    }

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
