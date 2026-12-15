package service;

import model.Bird;
import model.RescueCoordinator;
import model.RescueIncident;
import model.RescueTeam;
import model.TeamStatus;
import model.User;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TeamMatchingServiceTest {

    private final TeamMatchingService matchingService = new TeamMatchingService();

    private RescueIncident createIncident() {

        Bird bird = new Bird("Injured", 2);

        User reporter = new User("John Smith", "0771234567");

        RescueCoordinator coordinator = new RescueCoordinator("STAFF001", "Alex Brown", "0779876543");

        return new RescueIncident("INC001", bird, "Kandy", false, null, reporter, coordinator);
    }

    private RescueTeam createTeam(String teamId, List<String> supportedAnimalTypes) {

        return new RescueTeam(teamId, "Wildlife Rescue Team", null, supportedAnimalTypes, List.of("Animal Rescue"), List.of("First Aid Kit"), 3);
    }

    @Test
    void testFindSuitableTeams() {

        RescueIncident incident = createIncident();

        RescueTeam suitableTeam = createTeam("TEAM001", List.of("Bird"));

        RescueTeam unavailableTeam = createTeam("TEAM002", List.of("Bird"));
        unavailableTeam.setStatus(TeamStatus.UNAVAILABLE);

        RescueTeam fullTeam = createTeam("TEAM003", List.of("Bird"));
        fullTeam.setCurrentWorkload(3);

        RescueTeam incompatibleTeam = createTeam("TEAM004", List.of("Mammal"));

        List<RescueTeam> result = matchingService.findSuitableTeams(incident, List.of(suitableTeam, unavailableTeam, fullTeam, incompatibleTeam));

        assertEquals(1, result.size());
        assertEquals("TEAM001", result.get(0).getTeamId());
    }

    @Test
    void testRejectNullIncident() {

        assertThrows(IllegalArgumentException.class, () -> matchingService.findSuitableTeams(null, List.of(createTeam("TEAM001", List.of("Bird")))));
    }

    @Test
    void testRejectNullTeamList() {

        assertThrows(IllegalArgumentException.class, () -> matchingService.findSuitableTeams(createIncident(), null));
    }
}
