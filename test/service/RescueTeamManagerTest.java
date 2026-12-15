package service;

import data.CSVFileManager;
import model.RescueTeam;
import model.RescueTeamMember;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import parser.Parser;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RescueTeamManagerTest {

    @TempDir
    Path tempDirectory;

    private CSVFileManager csvFileManager;
    private Parser parser;
    private RescueTeamManager rescueTeamManager;

    @BeforeEach
    void setUp() throws IOException {

        csvFileManager = new CSVFileManager(tempDirectory.resolve("incidents.csv").toString(), tempDirectory.resolve("rescue_teams.csv").toString(), tempDirectory.resolve("team_members.csv").toString());

        parser = new Parser();
        rescueTeamManager = new RescueTeamManager(csvFileManager, parser);
    }

    private RescueTeam createTeam(String teamId) {
        return new RescueTeam(teamId, "Wildlife Rescue Team", List.of(), List.of("Bird", "Mammal"), List.of("Animal Rescue"), List.of("First Aid Kit"), 3);
    }

    @Test
    void testAddTeamAndValidation() throws IOException {

        RescueTeam team = createTeam("TEAM001");

        rescueTeamManager.addTeam(team);

        assertNotNull(rescueTeamManager.findTeamById("TEAM001"));
        assertEquals(1, rescueTeamManager.getAllTeams().size());

        assertThrows(IllegalArgumentException.class, () -> rescueTeamManager.addTeam(null));

        assertThrows(IllegalArgumentException.class, () -> rescueTeamManager.addTeam(createTeam("TEAM001")));

        assertEquals(1, rescueTeamManager.getAllTeams().size());
    }

    //Team member
    @Test
    void testAddTeamMemberAndValidation() throws IOException {

        rescueTeamManager.addTeam(createTeam("TEAM001"));

        RescueTeamMember firstMember = new RescueTeamMember("STAFF001", "John Smith", "0771234567");

        rescueTeamManager.addTeamMember("TEAM001", firstMember);

        assertEquals(1, rescueTeamManager.findTeamById("TEAM001").getTeamMembers().size());

        assertNotNull(rescueTeamManager.findMemberById("STAFF001"));

        RescueTeamMember duplicateMember = new RescueTeamMember("STAFF001", "David Smith", "0711234567");

        assertThrows(IllegalArgumentException.class, () -> rescueTeamManager.addTeamMember("TEAM001", duplicateMember));

        RescueTeamMember anotherMember = new RescueTeamMember("STAFF002", "Alex Smith", "0721234567");

        assertThrows(IllegalArgumentException.class, () -> rescueTeamManager.addTeamMember("UNKNOWN", anotherMember));

        assertEquals(1, rescueTeamManager.findTeamById("TEAM001").getTeamMembers().size());
    }

    //Saving a rescue team
    @Test
    void testSaveAndLoadTeamsAndMembersFromCsv() throws IOException {

        RescueTeam team = createTeam("TEAM003");
        rescueTeamManager.addTeam(team);

        RescueTeamMember member = new RescueTeamMember("STAFF003", "Alex Smith", "0771234567");

        rescueTeamManager.addTeamMember("TEAM003", member);

        List<String[]> teamRows = csvFileManager.readRescueTeamRows();

        assertEquals(1, teamRows.size());
        assertEquals("TEAM003", teamRows.get(0)[0]);
        assertEquals("Wildlife Rescue Team", teamRows.get(0)[1]);

        //Loading form saved files
        RescueTeamManager newManager = new RescueTeamManager(csvFileManager, parser);

        newManager.loadTeams();

        RescueTeam loadedTeam = newManager.findTeamById("TEAM003");

        assertNotNull(loadedTeam);
        assertEquals("Wildlife Rescue Team", loadedTeam.getTeamName());

        assertEquals(1, loadedTeam.getTeamMembers().size());

        assertEquals("STAFF003", loadedTeam.getTeamMembers().get(0).getStaffId());

        assertNotNull(newManager.findMemberById("STAFF003"));
    }

    //team finding by search
    @Test
    void testFindTeamById() throws IOException {

        rescueTeamManager.addTeam(createTeam("TEAM004"));

        RescueTeam foundTeam = rescueTeamManager.findTeamById("TEAM004");

        assertNotNull(foundTeam);
        assertEquals("TEAM004", foundTeam.getTeamId());
        assertEquals("Wildlife Rescue Team", foundTeam.getTeamName());
    }
}
