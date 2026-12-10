package model;

import java.util.ArrayList;
import java.util.List;

public class RescueTeam {

    private final String teamId;
    private String teamName;

    private List<RescueTeamMember> teamMembers;
    private List<String> supportedAnimalTypes;
    private List<String> rescueSkills;
    private List<String> availableEquipment;

    private TeamStatus status;
    private int currentWorkload;
    private int maxSimultaneousIncidents;


    public RescueTeam(
            String teamId,
            String teamName,
            List<RescueTeamMember> teamMembers,
            List<String> supportedAnimalTypes,
            List<String> rescueSkills,
            List<String> availableEquipment,
            int maxSimultaneousIncidents) {

        if (teamId == null || teamId.trim().isEmpty()) {
            throw new IllegalArgumentException("Team ID is required.");
        }

        if (teamName == null || teamName.trim().isEmpty()) {
            throw new IllegalArgumentException("Team name is required.");
        }

        if (maxSimultaneousIncidents <= 0) {
            throw new IllegalArgumentException(
                    "Maximum simultaneous incidents must be greater than zero."
            );
        }

        this.teamId = teamId;
        this.teamName = teamName;

        this.teamMembers = new ArrayList<>();

        if (teamMembers != null) {
            this.teamMembers.addAll(teamMembers);
        }

        this.supportedAnimalTypes = new ArrayList<>();

        if (supportedAnimalTypes != null) {
            this.supportedAnimalTypes.addAll(supportedAnimalTypes);
        }

        this.rescueSkills = new ArrayList<>();

        if (rescueSkills != null) {
            this.rescueSkills.addAll(rescueSkills);
        }

        this.availableEquipment = new ArrayList<>();

        if (availableEquipment != null) {
            this.availableEquipment.addAll(availableEquipment);
        }

        this.status = TeamStatus.AVAILABLE;
        this.currentWorkload = 0;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
    }


    // Getters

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


    // Setters

    public void setTeamName(String teamName) {
        if (teamName == null || teamName.trim().isEmpty()) {
            throw new IllegalArgumentException("Team name is required.");
        }

        this.teamName = teamName;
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
            throw new IllegalArgumentException(
                    "Workload cannot exceed the maximum simultaneous incidents."
            );
        }

        this.currentWorkload = currentWorkload;
    }

    public void setMaxSimultaneousIncidents(int maxSimultaneousIncidents) {
        if (maxSimultaneousIncidents <= 0) {
            throw new IllegalArgumentException(
                    "Maximum simultaneous incidents must be greater than zero."
            );
        }

        if (maxSimultaneousIncidents < currentWorkload) {
            throw new IllegalArgumentException(
                    "Maximum incidents cannot be less than the current workload."
            );
        }

        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
    }


    // Team member management

    public void addTeamMember(RescueTeamMember member) {
        if (member == null) {
            throw new IllegalArgumentException("Team member is required.");
        }

        teamMembers.add(member);
    }

    public void removeTeamMember(RescueTeamMember member) {
        teamMembers.remove(member);
    }


    // Rescue skill management

    public void addRescueSkill(String skill) {
        if (skill == null || skill.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill is required.");
        }

        rescueSkills.add(skill);
    }


    // Equipment management

    public void addEquipment(String equipment) {
        if (equipment == null || equipment.trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment is required.");
        }

        availableEquipment.add(equipment);
    }


    // Supported animal management

    public void addSupportedAnimalType(String animalType) {
        if (animalType == null || animalType.trim().isEmpty()) {
            throw new IllegalArgumentException("Animal type is required.");
        }

        supportedAnimalTypes.add(animalType);
    }
}
