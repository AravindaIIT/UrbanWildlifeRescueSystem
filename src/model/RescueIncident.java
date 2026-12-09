package model;

import java.util.ArrayList;
import java.util.List;

public class RescueIncident {

    private final String incidentId;

    private Animal animal;

    private String location;
    private boolean immediateDanger;
    private List<String> specialRequirements;

    private final User reporter;
    private final OrganisationStaff recordedBy;

    private IncidentPriority priority;
    private IncidentStatus status;

    private String assignedTeamId;


    public RescueIncident(
            String incidentId,
            Animal animal,
            String location,
            boolean immediateDanger,
            List<String> specialRequirements,
            User reporter,
            OrganisationStaff recordedBy) {

        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Incident ID is required.");
        }

        if (animal == null) {
            throw new IllegalArgumentException("Animal information is required.");
        }

        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location is required.");
        }

        if (reporter == null) {
            throw new IllegalArgumentException("Reporter information is required.");
        }

        if (recordedBy == null) {
            throw new IllegalArgumentException("Recorder information is required.");
        }

        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location;
        this.immediateDanger = immediateDanger;

        if (specialRequirements == null) {
            this.specialRequirements = new ArrayList<>();
        } else {
            this.specialRequirements = new ArrayList<>(specialRequirements);
        }

        this.reporter = reporter;
        this.recordedBy = recordedBy;

        this.priority = IncidentPriority.UNASSESSED;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
        this.assignedTeamId = null;
    }


    // Getters

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getLocation() {
        return location;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public List<String> getSpecialRequirements() {
        return new ArrayList<>(specialRequirements);
    }

    public User getReporter() {
        return reporter;
    }

    public OrganisationStaff getRecordedBy() {
        return recordedBy;
    }

    public IncidentPriority getPriority() {
        return priority;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public String getAssignedTeamId() {
        return assignedTeamId;
    }


    // Setters

    public void setAnimal(Animal animal) {
        if (animal == null) {
            throw new IllegalArgumentException("Animal cannot be null.");
        }

        this.animal = animal;
    }

    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location is required.");
        }

        this.location = location;
    }

    public void setImmediateDanger(boolean immediateDanger) {
        this.immediateDanger = immediateDanger;
    }

    public void setPriority(IncidentPriority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Priority cannot be null.");
        }

        this.priority = priority;
    }

    public void setStatus(IncidentStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }

        this.status = status;
    }

    public void setAssignedTeamId(String assignedTeamId) {
        if (assignedTeamId != null && assignedTeamId.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid team ID.");
        }

        this.assignedTeamId = assignedTeamId;
    }


    // Special requirement management

    public void addSpecialRequirement(String requirement) {
        if (requirement == null || requirement.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Special requirement cannot be empty."
            );
        }

        specialRequirements.add(requirement);
    }

    public void removeSpecialRequirement(String requirement) {
        specialRequirements.remove(requirement);
    }
}
