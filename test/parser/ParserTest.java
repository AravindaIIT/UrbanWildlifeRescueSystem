package parser;

import model.Animal;
import model.AquaticAnimal;
import model.Bird;
import model.IncidentPriority;
import model.IncidentStatus;
import model.RescueIncident;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    private Parser parser;

    @BeforeEach
    void setUp() {
        parser = new Parser();
    }



    @Test
    void testParseBird() {
        Animal animal = parser.parseAnimal(
                "Bird",
                "",
                "Injured",
                "2"
        );

        assertInstanceOf(Bird.class, animal);
        assertEquals("Injured", animal.getCondition());
        assertEquals(2, animal.getNumberOfAnimals());
    }

    @Test
    void testParseAquaticAnimal() {
        Animal animal = parser.parseAnimal(
                "Aquatic Animal",
                "Fish",
                "Weak",
                "3"
        );

        assertInstanceOf(AquaticAnimal.class, animal);

        AquaticAnimal aquaticAnimal = (AquaticAnimal) animal;

        assertEquals("Fish", aquaticAnimal.getAnimalCategory());
        assertEquals("Weak", aquaticAnimal.getCondition());
        assertEquals(3, aquaticAnimal.getNumberOfAnimals());
    }

    @Test
    void testParseAnimalWithDifferentCapitalization() {
        Animal animal = parser.parseAnimal(
                "  bIrD  ",
                "",
                "Injured",
                "1"
        );

        assertInstanceOf(Bird.class, animal);
    }

    @Test
    void testParseAnimalWithMissingType() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parseAnimal("", "", "Injured", "1")
        );

        assertEquals("Animal type is required.", exception.getMessage());
    }

    @Test
    void testParseAnimalWithInvalidType() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parseAnimal("Unknown", "", "Injured", "1")
        );

        assertEquals(
                "Invalid animal type: Unknown",
                exception.getMessage()
        );
    }

    @Test
    void testParseAquaticAnimalWithoutCategory() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parseAnimal(
                        "Aquatic Animal",
                        "",
                        "Weak",
                        "1"
                )
        );

        assertEquals(
                "Animal category is required for aquatic animals.",
                exception.getMessage()
        );
    }

    @Test
    void testParseAnimalWithInvalidNumber() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parseAnimal("Bird", "", "Injured", "abc")
        );

        assertEquals("Invalid Number of animals: abc", exception.getMessage());
    }



    @Test
    void testParseList() {
        List<String> result = parser.parseList(
                "Swimming | Climbing | First Aid"
        );

        assertEquals(3, result.size());
        assertEquals("Swimming", result.get(0));
        assertEquals("Climbing", result.get(1));
        assertEquals("First Aid", result.get(2));
    }

    @Test
    void testParseListWithEmptyValue() {
        List<String> result = parser.parseList("");

        assertTrue(result.isEmpty());
    }

    @Test
    void testParseListWithNullValue() {
        List<String> result = parser.parseList(null);

        assertTrue(result.isEmpty());
    }

    @Test
    void testParseListWithEmptyItems() {
        List<String> result = parser.parseList(
                "Swimming ||  | Climbing | "
        );

        assertEquals(2, result.size());
        assertEquals("Swimming", result.get(0));
        assertEquals("Climbing", result.get(1));
    }

    //incidents

    private String[] createIncidentRow() {
        return new String[]{
                "INC001",
                "Bird",
                "",
                "Injured",
                "2",
                "Kandy",
                "yes",
                "Swimming | First Aid",
                "Test Reporter",
                "0771234567",
                "RC001",
                "Test Coordinator",
                "0711234567",
                "UNASSESSED",
                "PENDING_ASSIGNMENT",
                ""
        };
    }

    @Test
    void testParseIncident() {
        RescueIncident incident = parser.parseIncident(createIncidentRow());

        assertEquals("INC001", incident.getIncidentId());
        assertInstanceOf(Bird.class, incident.getAnimal());
        assertEquals("Kandy", incident.getLocation());
        assertTrue(incident.isImmediateDanger());

        assertEquals(2, incident.getSpecialRequirements().size());

        assertEquals("Test Reporter", incident.getReporter().getName());
        assertNotNull(incident.getRecordedBy());
        assertEquals("RC001", incident.getRecordedBy().getStaffId());

        assertEquals(IncidentPriority.UNASSESSED, incident.getPriority());
        assertEquals(IncidentStatus.PENDING_ASSIGNMENT, incident.getStatus());
        assertNull(incident.getAssignedTeamId());
    }

    @Test
    void testParseIncidentWithoutCoordinator() {
        String[] row = createIncidentRow();

        row[10] = "";
        row[11] = "";
        row[12] = "";

        RescueIncident incident = parser.parseIncident(row);

        assertNull(incident.getRecordedBy());
    }

    @Test
    void testParseIncidentWithIncompleteCoordinatorInformation() {
        String[] row = createIncidentRow();

        row[10] = "RC001";
        row[11] = "";
        row[12] = "0711234567";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parseIncident(row)
        );

        assertEquals(
                "Incomplete coordinator information.",
                exception.getMessage()
        );
    }

    @Test
    void testParseIncidentWithInvalidColumnCount() {
        String[] row = new String[]{"INC001", "Bird"};

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parseIncident(row)
        );

        assertEquals(
                "Invalid Incident CSV row. Expected 16 columns.",
                exception.getMessage()
        );
    }

    @Test
    void testParseIncidentWithInvalidBoolean() {
        String[] row = createIncidentRow();

        row[6] = "maybe";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parseIncident(row)
        );

        assertEquals(
                "Invalid immediate danger value: maybe",
                exception.getMessage()
        );
    }
}
