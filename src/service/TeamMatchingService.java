package service;

import model.RescueIncident;
import model.RescueTeam;
import model.TeamStatus;
import model.AquaticAnimal;

import util.SortUtil;

import java.util.ArrayList;
import java.util.List;

public class TeamMatchingService {

    //Find all suitable rescue teams
    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> rescueTeams) {

        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        if (incident.getAnimal() == null) {
            throw new IllegalArgumentException("Animal information is required.");
        }

        if (rescueTeams == null) {
            throw new IllegalArgumentException("Rescue team list cannot be null.");
        }

        String animalType = incident.getAnimal().getAnimalType();

        if (animalType == null || animalType.isBlank()) {
            throw new IllegalArgumentException("Animal type is required.");
        }

        List<RescueTeam> suitableTeams = new ArrayList<>();

        for (RescueTeam team : rescueTeams) {

            if (team == null) {
                continue;
            }

            if (isTeamSuitable(incident, animalType, team)) {
                suitableTeams.add(team);
            }
        }

        SortUtil.quickSortRescueTeams(suitableTeams);

        return suitableTeams;
    }

    private boolean isTeamSuitable(RescueIncident incident, String animalType, RescueTeam team) {

        if (team.getStatus() == null || team.getStatus() == TeamStatus.UNAVAILABLE) {
            return false;
        }

        if (team.getCurrentWorkload() >= team.getMaxSimultaneousIncidents()) {
            return false;
        }

        boolean supportsAnimalType = false;

        for (String supportedType : team.getSupportedAnimalTypes()) {

            if (supportedType != null && supportedType.equalsIgnoreCase(animalType)) {
                supportsAnimalType = true;
                break;
            }

            if (supportedType != null && incident.getAnimal() instanceof AquaticAnimal) {

                AquaticAnimal aquaticAnimal = (AquaticAnimal) incident.getAnimal();

                if (aquaticAnimal.getAnimalCategory() != null && supportedType.equalsIgnoreCase(aquaticAnimal.getAnimalCategory())) {
                    supportsAnimalType = true;
                    break;
                }
            }
        }

        if (!supportsAnimalType) {
            return false;
        }

        for (String requirement : incident.getSpecialRequirements()) {

            if (requirement == null || requirement.isBlank()) {
                continue;
            }

            if (!isRequirementAvailable(requirement, team)) {
                return false;
            }
        }

        return true;
    }

    private boolean isRequirementAvailable(String requirement, RescueTeam team) {

        String requiredItem = requirement.trim();

        for (String equipment : team.getAvailableEquipment()) {

            if (equipment != null && equipment.equalsIgnoreCase(requiredItem)) {
                return true;
            }
        }

        for (String skill : team.getRescueSkills()) {

            if (skill != null && skill.equalsIgnoreCase(requiredItem)) {
                return true;
            }
        }

        return false;
    }
}
