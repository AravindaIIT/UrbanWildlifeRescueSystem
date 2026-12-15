package service;

import model.Bird;
import model.IncidentPriority;
import model.RescueIncident;
import model.RescueCoordinator;
import model.User;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IncidentPriorityCalculatorTest {

    private final IncidentPriorityCalculator calculator =
            new IncidentPriorityCalculator();

    //generate incident
    private RescueIncident createIncident(
            boolean immediateDanger,
            int numberOfAnimals) {

        Bird bird = new Bird("Injured", numberOfAnimals);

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
                immediateDanger,
                null,
                reporter,
                coordinator
        );
    }

    @Test
    void testCalculateLowPriorityWithOneAnimal() {

        RescueIncident incident = createIncident(false, 1);

        IncidentPriority result =
                calculator.calculatePriority(incident);

        assertEquals(IncidentPriority.LOW, result);
    }

    @Test
    void testCalculateLowPriorityWithTwoAnimals() {

        RescueIncident incident = createIncident(false, 2);

        IncidentPriority result =
                calculator.calculatePriority(incident);

        assertEquals(IncidentPriority.LOW, result);
    }

    @Test
    void testCalculateMediumPriorityWithImmediateDanger() {

        RescueIncident incident = createIncident(true, 1);

        IncidentPriority result =
                calculator.calculatePriority(incident);

        assertEquals(IncidentPriority.MEDIUM, result);
    }

    @Test
    void testCalculateHighPriorityWithImmediateDangerAndTwoAnimals() {

        RescueIncident incident = createIncident(true, 2);

        IncidentPriority result =
                calculator.calculatePriority(incident);

        assertEquals(IncidentPriority.HIGH, result);
    }

    @Test
    void testCalculateCriticalPriorityWithImmediateDangerAndFiveAnimals() {

        RescueIncident incident = createIncident(true, 5);

        IncidentPriority result =
                calculator.calculatePriority(incident);

        assertEquals(IncidentPriority.CRITICAL, result);
    }

    @Test
    void testCalculateMediumPriorityWithFiveAnimalsWithoutImmediateDanger() {

        RescueIncident incident = createIncident(false, 5);

        IncidentPriority result =
                calculator.calculatePriority(incident);

        assertEquals(IncidentPriority.MEDIUM, result);
    }

    @Test
    void testCalculatePriorityWithNullIncident() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculatePriority(null)
        );
    }

    @Test
    void testAssessIncidentUpdatesPriority() {

        RescueIncident incident = createIncident(true, 2);

        calculator.assessIncident(incident);

        assertEquals(IncidentPriority.HIGH, incident.getPriority());
    }

    @Test
    void testAssessIncidentWithNullIncident() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.assessIncident(null)
        );
    }
}
