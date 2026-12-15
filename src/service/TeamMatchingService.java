package service;

import model.RescueIncident;
import model.RescueTeam;
import model.TeamStatus;

import util.SortUtil;

import java.util.ArrayList;
import java.util.List;

public class TeamMatchingService {

    //Find all suitable rescue teams
    public List<RescueTeam> findSuitableTeams(
            RescueIncident incident,
            List<RescueTeam> rescueTeams) {

        if (incident == null) {
            throw new IllegalArgumentException(
                    "Incident cannot be null."
            );
        }

        if (rescueTeams == null) {
            throw new IllegalArgumentException(
                    "Rescue team list cannot be null."
            );
        }


        List<RescueTeam> suitableTeams = new ArrayList<>();

        for (RescueTeam team : rescueTeams) {

            if (team == null) {
                continue;
            }

            if (isTeamSuitable(incident, team)) {
                suitableTeams.add(team);
            }
        }

        SortUtil.quickSortRescueTeams(suitableTeams);
        return suitableTeams;
    }

    // Check suitability of the team to incident
    private boolean isTeamSuitable(
            RescueIncident incident,
            RescueTeam team) {

        if (team.getStatus() == TeamStatus.UNAVAILABLE) {
            return false;
        }

        // Check maximum incidents
        if (team.getCurrentWorkload()
                >= team.getMaxSimultaneousIncidents()) {
            return false;
        }

        // Check animal compatibility
        String animalType = incident.getAnimal().getAnimalType();

        if (!team.getSupportedAnimalTypes().stream()
                .anyMatch(type -> type.equalsIgnoreCase(animalType))) {
            return false;
        }
        return true;
    }
}
