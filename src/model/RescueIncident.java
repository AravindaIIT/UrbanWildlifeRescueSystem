package model;

import java.util.ArrayList;
import java.util.List;

public class RescueIncident {

    private final String incidentId;

    private Animal animal;
    private String location;
    private boolean immediateDanger;
    private final List<String> specialRequirements;

    private final User reporter;
    private final OrganisationStaff recordedBy;

    private IncidentPriority priority;
    private IncidentStatus status;

    private String assignedTeamId;

    public RescueIncident(String incidentId, Animal animal, String location, boolean immediateDanger, List<String> specialRequirements, User reporter, OrganisationStaff recordedBy) {

        if (incidentId == null || incidentId.isBlank()) {
            throw new IllegalArgumentException("Incident ID is required.");
        }

        if (animal == null) {
            throw new IllegalArgumentException("Animal information is required.");
        }

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location is required.");
        }

        if (reporter == null) {
            throw new IllegalArgumentException("Reporter information is required.");
        }

        if (recordedBy == null) {
            throw new IllegalArgumentException("Recording staff information is required.");
        }

        this.incidentId = incidentId.trim();
        this.animal = animal;
        this.location = location.trim();
        this.immediateDanger = immediateDanger;
        this.reporter = reporter;
        this.recordedBy = recordedBy;

        this.specialRequirements = new ArrayList<>();

        if (specialRequirements != null) {
            for (String requirement : specialRequirements) {
                validateSpecialRequirement(requirement);
                this.specialRequirements.add(requirement.trim());
            }
        }

        this.priority = IncidentPriority.UNASSESSED;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
    }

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

    public void setAnimal(Animal animal) {
        if (animal == null) {
            throw new IllegalArgumentException("Animal cannot be null.");
        }

        this.animal = animal;
    }

    public void setLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location is required.");
        }

        this.location = location.trim();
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
        if (assignedTeamId != null && assignedTeamId.isBlank()) {
            throw new IllegalArgumentException("Invalid team ID.");
        }

        if (assignedTeamId != null) {
            assignedTeamId = assignedTeamId.trim();
        }

        this.assignedTeamId = assignedTeamId;
    }

    public void addSpecialRequirement(String requirement) {
        validateSpecialRequirement(requirement);
        specialRequirements.add(requirement.trim());
    }

    public void removeSpecialRequirement(String requirement) {
        if (requirement != null) {
            specialRequirements.remove(requirement.trim());
        }
    }

    private void validateSpecialRequirement(String requirement) {
        if (requirement == null || requirement.isBlank()) {
            throw new IllegalArgumentException("Special requirement cannot be empty.");
        }
    }
}
