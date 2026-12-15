package service;

import model.RescueIncident;
import model.RescueTeam;
import model.TeamStatus;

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

            if (isTeamSuitable(animalType, team)) {
                suitableTeams.add(team);
            }
        }

        SortUtil.quickSortRescueTeams(suitableTeams);

        return suitableTeams;
    }


    private boolean isTeamSuitable(String animalType, RescueTeam team) {

        if (team.getStatus() == null || team.getStatus() == TeamStatus.UNAVAILABLE) {
            return false;
        }

        // Check maximum incidents
        if (team.getCurrentWorkload() >= team.getMaxSimultaneousIncidents()) {
            return false;
        }

        // Check animal compatibility
        for (String supportedType : team.getSupportedAnimalTypes()) {

            if (supportedType != null && supportedType.equalsIgnoreCase(animalType)) {
                return true;
            }
        }

        return false;
    }
}
