package model;

import java.util.ArrayList;
import java.util.List;

public class RescueTeam {

    private final String teamId;
    private String teamName;

    private List<String> teamMembers;
    private List<String> supportedAnimalTypes;
    private List<String> rescueSkills;
    private List<String> availableEquipment;

    private TeamStatus status;
    private int currentWorkload;


    public RescueTeam(
            String teamId,
            String teamName,
            List<String> teamMembers,
            List<String> supportedAnimalTypes,
            List<String> rescueSkills,
            List<String> availableEquipment) {

        if (teamId == null || teamId.trim().isEmpty()) {
            throw new IllegalArgumentException("Team ID is required.");
        }

        if (teamName == null || teamName.trim().isEmpty()) {
            throw new IllegalArgumentException("Team name is required.");
        }

        this.teamId = teamId;
        this.teamName = teamName;

        if (teamMembers == null) {
            this.teamMembers = new ArrayList<>();
        } else {
            this.teamMembers = new ArrayList<>(teamMembers);
        }

        if (supportedAnimalTypes == null) {
            this.supportedAnimalTypes = new ArrayList<>();
        } else {
            this.supportedAnimalTypes = new ArrayList<>(supportedAnimalTypes);
        }

        if (rescueSkills == null) {
            this.rescueSkills = new ArrayList<>();
        } else {
            this.rescueSkills = new ArrayList<>(rescueSkills);
        }

        if (availableEquipment == null) {
            this.availableEquipment = new ArrayList<>();
        } else {
            this.availableEquipment = new ArrayList<>(availableEquipment);
        }

        this.status = TeamStatus.AVAILABLE;
        this.currentWorkload = 0;
    }


    // Getters

    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public List<String> getTeamMembers() {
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
            throw new IllegalArgumentException(
                    "Workload cannot be negative."
            );
        }

        this.currentWorkload = currentWorkload;
    }


    // Team member management

    public void addTeamMember(String memberName) {
        if (memberName == null || memberName.trim().isEmpty()) {
            throw new IllegalArgumentException("Member name is required.");
        }

        teamMembers.add(memberName);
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
