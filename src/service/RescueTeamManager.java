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
    private final List<String[]> orphanMemberRows;

    private final CSVFileManager csvFileManager;
    private final Parser parser;

    public RescueTeamManager(CSVFileManager csvFileManager, Parser parser) {
        if (csvFileManager == null) throw new IllegalArgumentException("CSVFileManager cannot be null.");
        if (parser == null) throw new IllegalArgumentException("Parser cannot be null.");
        this.csvFileManager = csvFileManager;
        this.parser = parser;
        this.rescueTeams = new ArrayList<>();
        this.orphanMemberRows = new ArrayList<>();
    }

    // Loads rescue teams from parser
    public void loadTeams() throws IOException {

        synchronized (CSVFileManager.class) {

            List<RescueTeam> loadedTeams = new ArrayList<>();
            List<String[]> loadedOrphanRows = new ArrayList<>();
            List<String> loadedStaffIds = new ArrayList<>();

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

                if (containsStaffId(loadedStaffIds, member.getStaffId())) {
                    throw new IllegalArgumentException("Duplicate staff ID: " + member.getStaffId());
                }

                loadedStaffIds.add(member.getStaffId());

                RescueTeam team = findTeamById(loadedTeams, teamId);

                if (team == null) {
                    loadedOrphanRows.add(row.clone());
                    continue;
                }

                team.addTeamMember(member);
            }

            rescueTeams.clear();
            rescueTeams.addAll(loadedTeams);

            orphanMemberRows.clear();
            orphanMemberRows.addAll(loadedOrphanRows);

            if (!orphanMemberRows.isEmpty()) {
                System.out.println();
                System.out.println("WARNING: " + orphanMemberRows.size() + " team member record(s) could not be attached because their rescue teams were not found.");
                System.out.println("These records have been preserved and will be saved.");
            }
        }
    }

    // Returns all rescue teams
    public List<RescueTeam> getAllTeams() {

        synchronized (CSVFileManager.class) {
            return new ArrayList<>(rescueTeams);
        }
    }

    //searches a team
    public RescueTeam findTeamById(String teamId) {

        synchronized (CSVFileManager.class) {

            if (teamId == null || teamId.trim().isEmpty()) return null;

            return SearchUtil.binarySearchRescueTeamById(rescueTeams, teamId.trim());
        }
    }

    // Searches for a team member using staff ID
    public RescueTeamMember findMemberById(String staffId) {

        synchronized (CSVFileManager.class) {

            if (staffId == null || staffId.trim().isEmpty()) return null;

            return findMemberById(rescueTeams, staffId);
        }
    }

    // Adds a new team
    public void addTeam(RescueTeam team) throws IOException {

        synchronized (CSVFileManager.class) {

            if (team == null) throw new IllegalArgumentException("Rescue team cannot be null.");

            if (findTeamById(team.getTeamId()) != null) {
                throw new IllegalArgumentException("A team with this ID already exists.");
            }

            List<RescueTeamMember> attachedMembers = new ArrayList<>();
            List<String[]> matchedRows = new ArrayList<>();

            for (String[] row : orphanMemberRows) {

                if (row[3].trim().equalsIgnoreCase(team.getTeamId())) {

                    RescueTeamMember member = parser.parseTeamMember(row);

                    if (findMemberById(member.getStaffId()) != null) {
                        throw new IllegalArgumentException("A member with this staff ID already exists.");
                    }

                    team.addTeamMember(member);
                    attachedMembers.add(member);
                    matchedRows.add(row);
                }
            }

            rescueTeams.add(team);
            SortUtil.quickSortRescueTeams(rescueTeams);

            try {
                saveTeams();

                orphanMemberRows.removeAll(matchedRows);

            } catch (IOException | RuntimeException e) {

                rescueTeams.remove(team);

                for (RescueTeamMember member : attachedMembers) {
                    team.removeTeamMember(member);
                }

                throw e;
            }
        }
    }

    // Add a member to a team
    public void addTeamMember(String teamId, RescueTeamMember member) throws IOException {

        synchronized (CSVFileManager.class) {

            if (member == null) throw new IllegalArgumentException("Team member cannot be null.");

            RescueTeam team = findTeamById(teamId);

            if (team == null) throw new IllegalArgumentException("Rescue team not found.");

            if (findMemberById(member.getStaffId()) != null || containsOrphanStaffId(member.getStaffId())) {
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
    }

    // Saves all team data
    public void saveTeams() throws IOException {

        synchronized (CSVFileManager.class) {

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

            // members without teams
            for (String[] orphanRow : orphanMemberRows) {
                memberRows.add(orphanRow.clone());
            }

            csvFileManager.saveRescueTeamRows(teamRows);
            csvFileManager.saveTeamMemberRows(memberRows);
        }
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

    private boolean containsStaffId(List<String> staffIds, String staffId) {

        for (String existingId : staffIds) {

            if (existingId.equalsIgnoreCase(staffId.trim())) {
                return true;
            }
        }

        return false;
    }

    private boolean containsOrphanStaffId(String staffId) {

        for (String[] row : orphanMemberRows) {

            if (row[0].trim().equalsIgnoreCase(staffId.trim())) {
                return true;
            }
        }

        return false;
    }
}
