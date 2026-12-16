
package service;

import model.IncidentPriority;
import model.IncidentStatus;
import model.RescueTeam;
import model.RescueIncident;
import model.TeamStatus;
import parser.Parser;
import parser.IncidentCSVMapper;
import data.CSVFileManager;
import util.SearchUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class IncidentManager {

    //prevent concurrent submissions
    private static final Set<String> RESERVED_INCIDENT_IDS = new HashSet<>();

    private final List<RescueIncident> incidents;
    private final CSVFileManager csvFileManager;
    private final Parser parser;
    private RescueTeamManager rescueTeamManager;

    private final IncidentPriorityCalculator priorityCalculator;
    private final TeamMatchingService teamMatchingService;
    private final IncidentCSVMapper incidentCSVMapper;

    public IncidentManager(CSVFileManager csvFileManager, Parser parser) {

        if (csvFileManager == null) {
            throw new IllegalArgumentException("CSVFileManager cannot be null.");
        }

        if (parser == null) {
            throw new IllegalArgumentException("Parser cannot be null.");
        }

        this.incidents = new ArrayList<>();
        this.csvFileManager = csvFileManager;
        this.parser = parser;

        this.priorityCalculator = new IncidentPriorityCalculator();
        this.teamMatchingService = new TeamMatchingService();
        this.incidentCSVMapper = new IncidentCSVMapper();
    }

    public IncidentManager(CSVFileManager csvFileManager, Parser parser, RescueTeamManager rescueTeamManager) {

        this(csvFileManager, parser);

        if (rescueTeamManager == null) {
            throw new IllegalArgumentException("RescueTeamManager cannot be null.");
        }

        this.rescueTeamManager = rescueTeamManager;
    }

    public void loadIncidents() throws IOException {

        synchronized (CSVFileManager.class) {

            List<String[]> rows = csvFileManager.readIncidentRows();
            List<RescueIncident> loadedIncidents = new ArrayList<>();

            for (String[] row : rows) {

                RescueIncident incident = parser.parseIncident(row);

                for (RescueIncident existingIncident : loadedIncidents) {

                    if (existingIncident.getIncidentId().equalsIgnoreCase(incident.getIncidentId())) {
                        throw new IllegalArgumentException("Duplicate incident ID found: " + incident.getIncidentId());
                    }
                }

                loadedIncidents.add(incident);
            }

            incidents.clear();
            incidents.addAll(loadedIncidents);
        }
    }

    // Returns all incidents
    public List<RescueIncident> getAllIncidents() {

        synchronized (CSVFileManager.class) {
            return new ArrayList<>(incidents);
        }
    }

    // Finds incident using ID
    public RescueIncident findIncidentById(String incidentId) {

        synchronized (CSVFileManager.class) {

            if (incidentId == null || incidentId.isBlank()) {
                return null;
            }

            for (RescueIncident incident : incidents) {

                if (incident.getIncidentId().equalsIgnoreCase(incidentId.trim())) {
                    return incident;
                }
            }

            return null;
        }
    }

    public String generateIncidentId() {

        synchronized (CSVFileManager.class) {

            int nextNumber = 1;

            while (true) {

                String incidentId = String.format("INC%03d", nextNumber);

                if (findIncidentById(incidentId) == null && !RESERVED_INCIDENT_IDS.contains(incidentId)) {

                    RESERVED_INCIDENT_IDS.add(incidentId);
                    return incidentId;
                }

                nextNumber++;
            }
        }
    }

    public void addIncident(RescueIncident incident) throws IOException {

        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        synchronized (CSVFileManager.class) {

            // Refresh from the CSV before adding, so another manager's latest changes are not overwritten.
            List<String[]> rows = csvFileManager.readIncidentRows();
            List<RescueIncident> latestIncidents = new ArrayList<>();

            for (String[] row : rows) {
                latestIncidents.add(parser.parseIncident(row));
            }

            incidents.clear();
            incidents.addAll(latestIncidents);

            if (findIncidentById(incident.getIncidentId()) != null) {
                RESERVED_INCIDENT_IDS.remove(incident.getIncidentId());
                throw new IllegalArgumentException("An incident with this ID already exists.");
            }

            incidents.add(incident);

            try {
                saveIncidents();

            } catch (IOException | RuntimeException e) {
                incidents.remove(incident);
                RESERVED_INCIDENT_IDS.remove(incident.getIncidentId());
                throw e;
            }

            RESERVED_INCIDENT_IDS.remove(incident.getIncidentId());
        }
    }

    // Assesses and saves priority
    public IncidentPriority assessIncidentPriority(String incidentId) throws IOException {

        synchronized (CSVFileManager.class) {

            RescueIncident incident = findIncidentById(incidentId);

            if (incident == null) {
                throw new IllegalArgumentException("Incident not found.");
            }

            IncidentPriority previousPriority = incident.getPriority();

            priorityCalculator.assessIncident(incident);

            try {
                saveIncidents();

            } catch (IOException | RuntimeException e) {
                incident.setPriority(previousPriority);
                throw e;
            }

            return incident.getPriority();
        }
    }

    //find suitable rescue team for an incident
    public List<RescueTeam> findSuitableTeams(String incidentId) {

        synchronized (CSVFileManager.class) {

            if (rescueTeamManager == null) {
                throw new IllegalStateException("RescueTeamManager has not been initialised.");
            }

            RescueIncident incident = findIncidentById(incidentId);

            if (incident == null) {
                throw new IllegalArgumentException("Incident not found.");
            }

            return teamMatchingService.findSuitableTeams(incident, rescueTeamManager.getAllTeams());
        }
    }

    public void assignRescueTeam(String incidentId, String teamId) throws IOException {

        synchronized (CSVFileManager.class) {

            if (rescueTeamManager == null) {
                throw new IllegalStateException("RescueTeamManager has not been initialised.");
            }

            RescueIncident incident = findIncidentById(incidentId);

            if (incident == null) {
                throw new IllegalArgumentException("Incident not found.");
            }

            if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
                throw new IllegalStateException("Only incidents pending assignment can be assigned.");
            }

            List<RescueTeam> suitableTeams = findSuitableTeams(incidentId);

            RescueTeam selectedTeam = SearchUtil.binarySearchRescueTeamById(suitableTeams, teamId);

            if (selectedTeam == null) {
                throw new IllegalArgumentException("The selected rescue team is not suitable for this incident.");
            }

            String previousAssignedTeamId = incident.getAssignedTeamId();
            IncidentStatus previousIncidentStatus = incident.getStatus();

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

                incident.setAssignedTeamId(previousAssignedTeamId);
                incident.setStatus(previousIncidentStatus);

                selectedTeam.setCurrentWorkload(previousWorkload);
                selectedTeam.setStatus(previousTeamStatus);

                throw e;
            }
        }
    }

    //get all incidents of a team
    public List<RescueIncident> getIncidentsByTeamId(String teamId) {

        synchronized (CSVFileManager.class) {

            if (teamId == null || teamId.isBlank()) {
                throw new IllegalArgumentException("Team ID cannot be empty.");
            }

            List<RescueIncident> assignedIncidents = new ArrayList<>();

            for (RescueIncident incident : incidents) {

                if (incident.getAssignedTeamId() != null && incident.getAssignedTeamId().equalsIgnoreCase(teamId.trim())) {
                    assignedIncidents.add(incident);
                }
            }

            return assignedIncidents;
        }
    }

    public void updateIncidentStatus(String incidentId, IncidentStatus newStatus) throws IOException {

        synchronized (CSVFileManager.class) {

            if (newStatus == null) {
                throw new IllegalArgumentException("Incident status cannot be null.");
            }

            RescueIncident incident = findIncidentById(incidentId);

            if (incident == null) {
                throw new IllegalArgumentException("Incident not found.");
            }

            IncidentStatus previousStatus = incident.getStatus();

            if (previousStatus == IncidentStatus.COMPLETED) {
                throw new IllegalStateException("Completed incidents cannot be updated.");
            }

            if (newStatus == IncidentStatus.PENDING_ASSIGNMENT) {
                throw new IllegalArgumentException("An incident cannot be returned to pending assignment.");
            }

            if (newStatus == IncidentStatus.ASSIGNED) {
                throw new IllegalStateException("Use assignRescueTeam() to assign a rescue team.");
            }

            if (incident.getAssignedTeamId() == null) {
                throw new IllegalStateException("A rescue team must be assigned before starting the rescue.");
            }

            if (previousStatus == IncidentStatus.PENDING_ASSIGNMENT) {
                throw new IllegalStateException("A rescue team must be assigned before starting the rescue.");
            }

            if (previousStatus == IncidentStatus.ASSIGNED && newStatus != IncidentStatus.IN_PROGRESS && newStatus != IncidentStatus.COMPLETED) {
                throw new IllegalStateException("An assigned incident can only move to IN_PROGRESS or COMPLETED.");
            }

            if (previousStatus == IncidentStatus.IN_PROGRESS && newStatus != IncidentStatus.COMPLETED) {
                throw new IllegalStateException("An incident in progress can only move to COMPLETED.");
            }

            RescueTeam assignedTeam = null;
            int previousWorkload = 0;
            TeamStatus previousTeamStatus = null;

            if (newStatus == IncidentStatus.COMPLETED) {

                if (rescueTeamManager == null) {
                    throw new IllegalStateException("RescueTeamManager has not been initialised.");
                }

                assignedTeam = rescueTeamManager.findTeamById(incident.getAssignedTeamId());

                if (assignedTeam == null) {
                    throw new IllegalStateException("Assigned rescue team could not be found.");
                }

                previousWorkload = assignedTeam.getCurrentWorkload();
                previousTeamStatus = assignedTeam.getStatus();

                if (previousWorkload <= 0) {
                    throw new IllegalStateException("The assigned team's workload is already zero.");
                }
            }

            try {
                incident.setStatus(newStatus);

                if (assignedTeam != null) {

                    assignedTeam.setCurrentWorkload(previousWorkload - 1);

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
    }

    //save to csv
    public void saveIncidents() throws IOException {

        synchronized (CSVFileManager.class) {

            List<String[]> rows = new ArrayList<>();

            for (RescueIncident incident : incidents) {
                rows.add(incidentCSVMapper.toCSVRow(incident));
            }

            csvFileManager.saveIncidentRows(rows);
        }
    }
}
