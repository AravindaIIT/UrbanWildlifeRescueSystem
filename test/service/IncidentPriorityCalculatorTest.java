package service;

import model.Bird;
import model.IncidentPriority;
import model.RescueIncident;
import model.RescueCoordinator;
import model.User;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IncidentPriorityCalculatorTest {

    private final IncidentPriorityCalculator calculator = new IncidentPriorityCalculator();

    //generate incident
    private RescueIncident createIncident(boolean immediateDanger, int numberOfAnimals) {

        Bird bird = new Bird("Injured", numberOfAnimals);

        User reporter = new User("John Smith", "0771234567");

        RescueCoordinator coordinator = new RescueCoordinator("STAFF001", "Alex Brown", "0779876543");

        return new RescueIncident("INC001", bird, "Kandy", immediateDanger, null, reporter, coordinator);
    }

    @Test
    void testCalculatePriorityLevels() {
        assertEquals(IncidentPriority.LOW, calculator.calculatePriority(createIncident(false, 1)));

        assertEquals(IncidentPriority.LOW, calculator.calculatePriority(createIncident(false, 2)));

        assertEquals(IncidentPriority.MEDIUM, calculator.calculatePriority(createIncident(true, 1)));

        assertEquals(IncidentPriority.MEDIUM, calculator.calculatePriority(createIncident(false, 5)));

        assertEquals(IncidentPriority.HIGH, calculator.calculatePriority(createIncident(true, 2)));

        assertEquals(IncidentPriority.CRITICAL, calculator.calculatePriority(createIncident(true, 5)));
    }

    @Test
    void testCalculatePriorityWithNullIncident() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculatePriority(null));
    }

    @Test
    void testAssessIncidentUpdatesPriority() {
        RescueIncident incident = createIncident(true, 2);

        calculator.assessIncident(incident);

        assertEquals(IncidentPriority.HIGH, incident.getPriority());
    }

    @Test
    void testAssessIncidentWithNullIncident() {
        assertThrows(IllegalArgumentException.class, () -> calculator.assessIncident(null));
    }


    @Test
    void testCalculatePriorityBoundaryValues() {
        assertEquals(IncidentPriority.LOW, calculator.calculatePriority(createIncident(false, 4)));

        assertEquals(IncidentPriority.MEDIUM, calculator.calculatePriority(createIncident(false, 5)));

        assertEquals(IncidentPriority.HIGH, calculator.calculatePriority(createIncident(true, 4)));

        assertEquals(IncidentPriority.CRITICAL, calculator.calculatePriority(createIncident(true, 5)));
    }

}
