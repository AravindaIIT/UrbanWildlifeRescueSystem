package service;

import model.RescueTeam;
import model.RescueTeamMember;
import parser.Parser;
import data.CSVFileManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import util.SearchUtil;
import util.SortUtil;

public class RescueTeamManager {

    private final List<RescueTeam> rescueTeams;

    private final CSVFileManager csvFileManager;
    private final Parser parser;

    public RescueTeamManager(CSVFileManager csvFileManager, Parser parser) {

        if (csvFileManager == null) {
            throw new IllegalArgumentException("CSVFileManager cannot be null.");
        }

        if (parser == null) {
            throw new IllegalArgumentException("Parser cannot be null.");
        }

        this.csvFileManager = csvFileManager;
        this.parser = parser;
        this.rescueTeams = new ArrayList<>();
    }

    // Loads rescue teams from parser
    public void loadTeams() throws IOException {

        List<RescueTeam> loadedTeams = new ArrayList<>();

        // Load rescue teams
        List<String[]> teamRows = csvFileManager.readRescueTeamRows();

        for (String[] row : teamRows) {

            RescueTeam team = parser.parseRescueTeam(row);

            loadedTeams.add(team);
        }

        // binary search
        SortUtil.quickSortRescueTeams(loadedTeams);

        // Check for duplicate team IDs
        for (int i = 1; i < loadedTeams.size(); i++) {

            String previousId = loadedTeams.get(i - 1).getTeamId();
            String currentId = loadedTeams.get(i).getTeamId();

            if (previousId.equalsIgnoreCase(currentId)) {
                throw new IllegalArgumentException("Duplicate rescue team ID: " + currentId);
            }
        }

        // Load team members
        List<String[]> memberRows = csvFileManager.readTeamMemberRows();

        for (String[] row : memberRows) {

            RescueTeamMember member = parser.parseTeamMember(row);

            String teamId = row[3].trim();

            RescueTeam team = findTeamById(loadedTeams, teamId);

            if (team == null) {
                throw new IllegalArgumentException("Team not found for member: " + member.getStaffId());
            }

            if (findMemberById(loadedTeams, member.getStaffId()) != null) {
                throw new IllegalArgumentException("Duplicate staff ID: " + member.getStaffId());
            }

            team.addTeamMember(member);
        }

        rescueTeams.clear();
        rescueTeams.addAll(loadedTeams);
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

        return SearchUtil.binarySearchRescueTeamById(rescueTeams, teamId.trim());
    }

    // Searches for a team member using staff ID
    public RescueTeamMember findMemberById(String staffId) {

        if (staffId == null || staffId.trim().isEmpty()) {
            return null;
        }

        return findMemberById(rescueTeams, staffId);
    }

    // Adds a new team
    public void addTeam(RescueTeam team) throws IOException {

        if (team == null) {
            throw new IllegalArgumentException("Rescue team cannot be null.");
        }

        if (findTeamById(team.getTeamId()) != null) {
            throw new IllegalArgumentException("A team with this ID already exists.");
        }

        rescueTeams.add(team);

        SortUtil.quickSortRescueTeams(rescueTeams);

        try {
            saveTeams();

        } catch (IOException | RuntimeException e) {
            rescueTeams.remove(team);
            throw e;
        }
    }

    // Add a member to a team
    public void addTeamMember(String teamId, RescueTeamMember member) throws IOException {

        if (member == null) {
            throw new IllegalArgumentException("Team member cannot be null.");
        }

        RescueTeam team = findTeamById(teamId);

        if (team == null) {
            throw new IllegalArgumentException("Rescue team not found.");
        }

        if (findMemberById(member.getStaffId()) != null) {
            throw new IllegalArgumentException("A member with this staff ID already exists.");
        }

        team.addTeamMember(member);

        try {
            saveTeams();

        } catch (IOException | RuntimeException e) {
            team.removeTeamMember(member);
            throw e;
        }
    }

    // Saves all team data
    public void saveTeams() throws IOException {

        List<String[]> teamRows = new ArrayList<>();
        List<String[]> memberRows = new ArrayList<>();

        for (RescueTeam team : rescueTeams) {

            String[] teamData = {team.getTeamId(), team.getTeamName(), String.join("|", team.getSupportedAnimalTypes()), String.join("|", team.getRescueSkills()), String.join("|", team.getAvailableEquipment()), team.getStatus().name(), String.valueOf(team.getCurrentWorkload()), String.valueOf(team.getMaxSimultaneousIncidents())};

            teamRows.add(teamData);

            // Save members
            for (RescueTeamMember member : team.getTeamMembers()) {

                String[] memberData = {member.getStaffId(), member.getName(), member.getContactNumber(), team.getTeamId()};

                memberRows.add(memberData);
            }
        }

        csvFileManager.saveRescueTeamRows(teamRows);

        csvFileManager.saveTeamMemberRows(memberRows);
    }

    private RescueTeam findTeamById(List<RescueTeam> teams, String teamId) {

        for (RescueTeam team : teams) {

            if (team.getTeamId().equalsIgnoreCase(teamId.trim())) {
                return team;
            }
        }

        return null;
    }

    private RescueTeamMember findMemberById(List<RescueTeam> teams, String staffId) {

        for (RescueTeam team : teams) {

            for (RescueTeamMember member : team.getTeamMembers()) {

                if (member.getStaffId().equalsIgnoreCase(staffId.trim())) {
                    return member;
                }
            }
        }

        return null;
    }
}
