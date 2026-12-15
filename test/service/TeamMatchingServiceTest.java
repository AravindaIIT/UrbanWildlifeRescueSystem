package service;

import model.Bird;
import model.IncidentPriority;
import model.RescueCoordinator;
import model.RescueIncident;
import model.RescueTeam;
import model.TeamStatus;
import model.User;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TeamMatchingServiceTest {

    private final TeamMatchingService matchingService =
            new TeamMatchingService();

    private RescueIncident createIncident() {

        Bird bird = new Bird("Injured", 2);

        User reporter = new User(
                "John Smith",
                "0771234567"
        );

        RescueCoordinator coordinator = new RescueCoordinator(
                "STAFF001",
                "Alex Brown",
                "0779876543"
        );

        return new RescueIncident(
                "INC001",
                bird,
                "Kandy",
                false,
                null,
                reporter,
                coordinator
        );
    }



    private RescueTeam createTeam() {

        return new RescueTeam(
                "TEAM001",
                "Bird Rescue Team",
                null,
                List.of("Bird"),
                List.of("Animal Rescue"),
                List.of("First Aid Kit"),
                3
        );
    }

    @Test
    void testFindSuitableTeam() {

        RescueIncident incident = createIncident();
        RescueTeam team = createTeam();

        List<RescueTeam> result =
                matchingService.findSuitableTeams(
                        incident,
                        List.of(team)
                );

        assertEquals(1, result.size());
        assertEquals("TEAM001", result.get(0).getTeamId());
    }

    @Test
    void testExcludeUnavailableTeam() {

        RescueIncident incident = createIncident();
        RescueTeam team = createTeam();

        team.setStatus(TeamStatus.UNAVAILABLE);

        List<RescueTeam> result =
                matchingService.findSuitableTeams(
                        incident,
                        List.of(team)
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testExcludeTeamAtMaximumWorkload() {

        RescueIncident incident = createIncident();
        RescueTeam team = createTeam();

        team.setCurrentWorkload(3);

        List<RescueTeam> result =
                matchingService.findSuitableTeams(
                        incident,
                        List.of(team)
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testExcludeIncompatibleTeam() {

        RescueIncident incident = createIncident();

        RescueTeam team = new RescueTeam(
                "TEAM002",
                "Mammal Rescue Team",
                null,
                List.of("Mammal"),
                List.of("Animal Rescue"),
                List.of("First Aid Kit"),
                3
        );

        List<RescueTeam> result =
                matchingService.findSuitableTeams(
                        incident,
                        List.of(team)
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testRejectNullIncident() {

        assertThrows(
                IllegalArgumentException.class,
                () -> matchingService.findSuitableTeams(
                        null,
                        List.of(createTeam())
                )
        );
    }

    @Test
    void testRejectNullTeamList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> matchingService.findSuitableTeams(
                        createIncident(),
                        null
                )
        );
    }
}
