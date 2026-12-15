package service;

import model.RescueTeam;
import model.RescueTeamMember;
import parser.Parser;
import data.CSVFileManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import util.SearchUtil;

import java.util.Collections;
import java.util.Comparator;

public class RescueTeamManager {

    private List<RescueTeam> rescueTeams;

    private CSVFileManager csvFileManager;
    private Parser parser;

    public RescueTeamManager(CSVFileManager csvFileManager, Parser parser) {
        this.csvFileManager = csvFileManager;
        this.parser = parser;

        rescueTeams = new ArrayList<>();
    }


    // Loads rescue teams from parser
    public void loadTeams() throws IOException {

        rescueTeams.clear();

        // Load rescue teams
        List<String[]> teamRows =
                csvFileManager.readRescueTeamRows();

        for (String[] row : teamRows) {

            RescueTeam team = parser.parseRescueTeam(row);

            rescueTeams.add(team);
        }

        // Sort teams by ID before performing binary search
        Collections.sort(
                rescueTeams,
                Comparator.comparing(
                        RescueTeam::getTeamId,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        // Check for duplicate team IDs
        for (int i = 1; i < rescueTeams.size(); i++) {

            String previousId = rescueTeams.get(i - 1).getTeamId();
            String currentId = rescueTeams.get(i).getTeamId();

            if (previousId.equalsIgnoreCase(currentId)) {
                throw new IllegalArgumentException(
                        "Duplicate rescue team ID: " + currentId
                );
            }
        }

        // Load team members
        List<String[]> memberRows =
                csvFileManager.readTeamMemberRows();

        for (String[] row : memberRows) {

            RescueTeamMember member =
                    parser.parseTeamMember(row);

            String teamId = row[3].trim();

            RescueTeam team = findTeamById(teamId);

            if (team == null) {
                throw new IllegalArgumentException(
                        "Team not found for member: "
                                + member.getStaffId()
                );
            }

            if (findMemberById(member.getStaffId()) != null) {
                throw new IllegalArgumentException(
                        "Duplicate staff ID: " + member.getStaffId()
                );
            }

            team.addTeamMember(member);
        }
    }


    // Returns all rescue teams
    public List<RescueTeam> getAllTeams() {

        return new ArrayList<>(rescueTeams);
    }


    //searches a team
    public RescueTeam findTeamById(String teamId) {

        if (teamId == null || teamId.trim().isEmpty()) {
            return null;
        }

        return SearchUtil.binarySearchRescueTeamById(
                rescueTeams,
                teamId
        );
    }


    // Searches for a team member using staff ID
    public RescueTeamMember findMemberById(String staffId) {

        if (staffId == null || staffId.trim().isEmpty()) {
            return null;
        }

        for (RescueTeam team : rescueTeams) {

            for (RescueTeamMember member : team.getTeamMembers()) {

                if (member.getStaffId().equalsIgnoreCase(staffId.trim())) {
                    return member;
                }
            }
        }

        return null;
    }


    // Adds a new team
    public void addTeam(RescueTeam team) throws IOException {

        if (team == null) {
            throw new IllegalArgumentException(
                    "Rescue team cannot be null."
            );
        }

        if (findTeamById(team.getTeamId()) != null) {
            throw new IllegalArgumentException(
                    "A team with this ID already exists."
            );
        }
        rescueTeams.add(team);

        rescueTeams.sort(
                Comparator.comparing(
                        RescueTeam::getTeamId,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        try {
            saveTeams();

        } catch (IOException e) {
            rescueTeams.remove(team);
            throw e;
        }
    }


    // Add a member to a team
    public void addTeamMember(
            String teamId,
            RescueTeamMember member) throws IOException {

        if (member == null) {
            throw new IllegalArgumentException(
                    "Team member cannot be null."
            );
        }

        RescueTeam team = findTeamById(teamId);

        if (team == null) {
            throw new IllegalArgumentException(
                    "Rescue team not found."
            );
        }

        if (findMemberById(member.getStaffId()) != null) {
            throw new IllegalArgumentException(
                    "A member with this staff ID already exists."
            );
        }

        team.addTeamMember(member);

        try {
            saveTeams();

        } catch (IOException e) {
            team.removeTeamMember(member);
            throw new RuntimeException("Failed to save team member.", e);
        }
    }


    // Saves all team data
    public void saveTeams() throws IOException {

        List<String[]> teamRows = new ArrayList<>();
        List<String[]> memberRows = new ArrayList<>();

        for (RescueTeam team : rescueTeams) {

            String[] teamData = {
                    team.getTeamId(),
                    team.getTeamName(),
                    String.join("|", team.getSupportedAnimalTypes()),
                    String.join("|", team.getRescueSkills()),
                    String.join("|", team.getAvailableEquipment()),
                    team.getStatus().name(),
                    String.valueOf(team.getCurrentWorkload()),
                    String.valueOf(team.getMaxSimultaneousIncidents())
            };

            teamRows.add(teamData);


            // Save members
            for (RescueTeamMember member : team.getTeamMembers()) {

                String[] memberData = {
                        member.getStaffId(),
                        member.getName(),
                        member.getContactNumber(),
                        team.getTeamId()
                };

                memberRows.add(memberData);
            }
        }

        csvFileManager.saveRescueTeamRows(teamRows);

        csvFileManager.saveTeamMemberRows(memberRows);
    }
}
