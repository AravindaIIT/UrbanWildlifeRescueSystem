package model;

import java.util.ArrayList;
import java.util.List;

public class RescueTeam {

    private final String teamId;
    private String teamName;

    private final List<RescueTeamMember> teamMembers;
    private final List<String> supportedAnimalTypes;
    private final List<String> rescueSkills;
    private final List<String> availableEquipment;

    private TeamStatus status;
    private int currentWorkload;
    private int maxSimultaneousIncidents;


    public RescueTeam(String teamId, String teamName, List<RescueTeamMember> teamMembers, List<String> supportedAnimalTypes, List<String> rescueSkills, List<String> availableEquipment, int maxSimultaneousIncidents) {

        if (teamId == null || teamId.isBlank()) {
            throw new IllegalArgumentException("Team ID is required.");
        }

        if (teamName == null || teamName.isBlank()) {
            throw new IllegalArgumentException("Team name is required.");
        }

        if (supportedAnimalTypes == null || supportedAnimalTypes.isEmpty()) {
            throw new IllegalArgumentException("At least one supported animal type is required.");
        }

        if (rescueSkills == null || rescueSkills.isEmpty()) {
            throw new IllegalArgumentException("At least one rescue skill is required.");
        }

        if (availableEquipment == null || availableEquipment.isEmpty()) {
            throw new IllegalArgumentException("At least one equipment item is required.");
        }

        if (maxSimultaneousIncidents <= 0) {
            throw new IllegalArgumentException("Maximum simultaneous incidents must be greater than zero.");
        }

        this.teamId = teamId.trim();
        this.teamName = teamName.trim();

        this.teamMembers = new ArrayList<>();
        this.supportedAnimalTypes = new ArrayList<>();
        this.rescueSkills = new ArrayList<>();
        this.availableEquipment = new ArrayList<>();

        if (teamMembers != null) {
            for (RescueTeamMember member : teamMembers) {
                addTeamMember(member);
            }
        }

        for (String animalType : supportedAnimalTypes) {
            addSupportedAnimalType(animalType);
        }

        for (String skill : rescueSkills) {
            addRescueSkill(skill);
        }

        for (String equipment : availableEquipment) {
            addEquipment(equipment);
        }

        this.status = TeamStatus.AVAILABLE;
        this.currentWorkload = 0;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
    }


    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public List<RescueTeamMember> getTeamMembers() {
        return new ArrayList<>(teamMembers);
    }

    public List<String> getSupportedAnimalTypes() {
        return new ArrayList<>(supportedAnimalTypes);
    }

    public List<String> getRescueSkills() {
        return new ArrayList<>(rescueSkills);
    }

    public List<String> getAvailableEquipment() {
        return new ArrayList<>(availableEquipment);
    }

    public TeamStatus getStatus() {
        return status;
    }

    public int getCurrentWorkload() {
        return currentWorkload;
    }

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    public void setTeamName(String teamName) {
        if (teamName == null || teamName.isBlank()) {
            throw new IllegalArgumentException("Team name is required.");
        }

        this.teamName = teamName.trim();
    }

    public void setStatus(TeamStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Team status is required.");
        }

        this.status = status;
    }

    public void setCurrentWorkload(int currentWorkload) {
        if (currentWorkload < 0) {
            throw new IllegalArgumentException("Workload cannot be negative.");
        }

        if (currentWorkload > maxSimultaneousIncidents) {
            throw new IllegalArgumentException("Workload cannot exceed the maximum simultaneous incidents.");
        }

        this.currentWorkload = currentWorkload;
    }

    public void setMaxSimultaneousIncidents(int maxSimultaneousIncidents) {
        if (maxSimultaneousIncidents <= 0) {
            throw new IllegalArgumentException("Maximum simultaneous incidents must be greater than zero.");
        }

        if (maxSimultaneousIncidents < currentWorkload) {
            throw new IllegalArgumentException("Maximum incidents cannot be less than the current workload.");
        }

        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
    }

    // Team member management
    public void addTeamMember(RescueTeamMember member) {
        if (member == null) {
            throw new IllegalArgumentException("Team member is required.");
        }

        if (!teamMembers.contains(member)) {
            teamMembers.add(member);
        }
    }

    public void removeTeamMember(RescueTeamMember member) {
        if (member != null) {
            teamMembers.remove(member);
        }
    }

    // Rescue skill management
    public void addRescueSkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill is required.");
        }

        String cleanedSkill = skill.trim();

        if (!rescueSkills.contains(cleanedSkill)) {
            rescueSkills.add(cleanedSkill);
        }
    }

    // Equipment management
    public void addEquipment(String equipment) {
        if (equipment == null || equipment.isBlank()) {
            throw new IllegalArgumentException("Equipment is required.");
        }

        String cleanedEquipment = equipment.trim();

        if (!availableEquipment.contains(cleanedEquipment)) {
            availableEquipment.add(cleanedEquipment);
        }
    }

    // Supported animal management
    public void addSupportedAnimalType(String animalType) {
        if (animalType == null || animalType.isBlank()) {
            throw new IllegalArgumentException("Animal type is required.");
        }

        String cleanedAnimalType = animalType.trim();

        if (!supportedAnimalTypes.contains(cleanedAnimalType)) {
            supportedAnimalTypes.add(cleanedAnimalType);
        }
    }
}
