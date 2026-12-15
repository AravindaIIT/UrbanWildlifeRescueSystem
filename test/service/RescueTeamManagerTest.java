package service;

import data.CSVFileManager;
import model.RescueTeam;
import model.RescueTeamMember;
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

}
