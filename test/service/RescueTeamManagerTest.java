package service;

import data.CSVFileManager;
import model.RescueTeam;
import model.RescueTeamMember;
import model.RescueTeam;
import model.TeamStatus;
import org.junit.jupiter.api.Test;
import parser.Parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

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

        csvFileManager = new CSVFileManager(
                tempDirectory.resolve("incidents.csv").toString(),
                tempDirectory.resolve("rescue_teams.csv").toString(),
                tempDirectory.resolve("team_members.csv").toString()
        );

        parser = new Parser();
        rescueTeamManager = new RescueTeamManager(
                csvFileManager,
                parser
        );
    }


    @Test
    void testAddValidTeam() throws IOException {

        RescueTeam team = new RescueTeam(
                "TEAM001",
                "Wildlife Rescue Team",
                List.of(),
                List.of("Bird", "Mammal"),
                List.of("Animal Rescue"),
                List.of("First Aid Kit"),
                3
        );

        rescueTeamManager.addTeam(team);

        assertNotNull(rescueTeamManager.findTeamById("TEAM001"));
        assertEquals(1, rescueTeamManager.getAllTeams().size());
    }

    @Test
    void testAddNullTeam() {

        assertThrows(
                IllegalArgumentException.class,
                () -> rescueTeamManager.addTeam(null)
        );
    }

    @Test
    void testRejectDuplicateTeamId() throws IOException {

        RescueTeam firstTeam = new RescueTeam(
                "TEAM001",
                "First Team",
                List.of(),
                List.of("Bird"),
                List.of("Rescue"),
                List.of("First Aid Kit"),
                3
        );

        RescueTeam secondTeam = new RescueTeam(
                "TEAM001",
                "Second Team",
                List.of(),
                List.of("Mammal"),
                List.of("Medical"),
                List.of("Medical Kit"),
                2
        );

        rescueTeamManager.addTeam(firstTeam);

        assertThrows(
                IllegalArgumentException.class,
                () -> rescueTeamManager.addTeam(secondTeam)
        );
    }



    //Team member
    @Test
    void testAddValidTeamMember() throws IOException {

        RescueTeam team = new RescueTeam(
                "TEAM001",
                "Wildlife Rescue Team",
                List.of(),
                List.of("Bird", "Mammal"),
                List.of("Animal Rescue"),
                List.of("First Aid Kit"),
                3
        );

        rescueTeamManager.addTeam(team);

        RescueTeamMember member = new RescueTeamMember(
                "STAFF001",
                "John Smith",
                "0771234567"
        );

        rescueTeamManager.addTeamMember("TEAM001", member);

        assertEquals(1, rescueTeamManager.findTeamById("TEAM001")
                .getTeamMembers().size());

        assertNotNull(rescueTeamManager.findMemberById("STAFF001"));
    }

    //Duplicate team member

    @Test
    void testRejectDuplicateTeamMember() throws IOException {

        RescueTeam team = new RescueTeam(
                "TEAM001",
                "Wildlife Rescue Team",
                List.of(),
                List.of("Bird"),
                List.of("Animal Rescue"),
                List.of("First Aid Kit"),
                3
        );

        rescueTeamManager.addTeam(team);

        RescueTeamMember firstMember = new RescueTeamMember(
                "STAFF001",
                "John Smith",
                "0771234567"
        );

        RescueTeamMember secondMember = new RescueTeamMember(
                "STAFF001",
                "David Smith",
                "0711234567"
        );

        rescueTeamManager.addTeamMember("TEAM001", firstMember);

        assertThrows(
                IllegalArgumentException.class,
                () -> rescueTeamManager.addTeamMember("TEAM001", secondMember)
        );
    }

    //Team not exists

    @Test
    void testAddMemberToNonExistentTeam() {

        RescueTeamMember member = new RescueTeamMember(
                "STAFF002",
                "David Smith",
                "0711234567"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> rescueTeamManager.addTeamMember("UNKNOWN", member)
        );
    }

    //Saving a rescue team
    @Test
    void testSaveTeamToCsv() throws IOException {

        RescueTeam team = new RescueTeam(
                "TEAM002",
                "Bird Rescue Team",
                List.of(),
                List.of("Bird"),
                List.of("Animal Rescue"),
                List.of("First Aid Kit"),
                3
        );
        rescueTeamManager.addTeam(team);

        List<String[]> rows = csvFileManager.readRescueTeamRows();

        assertEquals(1, rows.size());
        assertEquals("TEAM002", rows.get(0)[0]);
        assertEquals("Bird Rescue Team", rows.get(0)[1]);
    }


    //Loading form saved files

    @Test
    void testLoadTeamsAndMembersFromCsv() throws IOException {

        RescueTeam team = new RescueTeam(
                "TEAM003",
                "Wildlife Rescue Team",
                List.of(),
                List.of("Bird", "Mammal"),
                List.of("Animal Rescue"),
                List.of("First Aid Kit"),
                3
        );

        rescueTeamManager.addTeam(team);

        RescueTeamMember member = new RescueTeamMember(
                "STAFF003",
                "Alex Smith",
                "0771234567"
        );

        rescueTeamManager.addTeamMember("TEAM003", member);

        RescueTeamManager newManager = new RescueTeamManager(
                csvFileManager,
                parser
        );

        newManager.loadTeams();

        RescueTeam loadedTeam =
                newManager.findTeamById("TEAM003");

        assertNotNull(loadedTeam);
        assertEquals("Wildlife Rescue Team", loadedTeam.getTeamName());

        assertEquals(1, loadedTeam.getTeamMembers().size());

        assertEquals(
                "STAFF003",
                loadedTeam.getTeamMembers().get(0).getStaffId()
        );

        assertNotNull(newManager.findMemberById("STAFF003"));
    }

    //team finding by search
    @Test
    void testFindTeamById() throws IOException {

        RescueTeam team = new RescueTeam(
                "TEAM004",
                "Wildlife Rescue Team",
                List.of(),
                List.of("Bird", "Mammal"),
                List.of("Animal Rescue"),
                List.of("First Aid Kit"),
                3
        );

        rescueTeamManager.addTeam(team);

        RescueTeam foundTeam =
                rescueTeamManager.findTeamById("TEAM004");

        assertNotNull(foundTeam);
        assertEquals("TEAM004", foundTeam.getTeamId());
        assertEquals("Wildlife Rescue Team", foundTeam.getTeamName());
    }
}
