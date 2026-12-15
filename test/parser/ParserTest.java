package parser;

import model.Animal;
import model.AquaticAnimal;
import model.Bird;
import model.Mammal;
import model.Reptile;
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
    void testParseAnimalTypes() {

        Animal bird = parser.parseAnimal("Bird", "", "Injured", "2");

        Animal mammal = parser.parseAnimal("Mammal", "", "Weak", "1");

        Animal reptile = parser.parseAnimal("Reptile", "", "Injured", "3");

        assertInstanceOf(Bird.class, bird);
        assertInstanceOf(Mammal.class, mammal);
        assertInstanceOf(Reptile.class, reptile);

        assertEquals("Injured", bird.getCondition());
        assertEquals(2, bird.getNumberOfAnimals());

        assertEquals("Weak", mammal.getCondition());
        assertEquals(1, mammal.getNumberOfAnimals());

        assertEquals("Injured", reptile.getCondition());
        assertEquals(3, reptile.getNumberOfAnimals());
    }

    @Test
    void testParseAquaticAnimal() {

        Animal animal = parser.parseAnimal("Aquatic Animal", "Fish", "Weak", "3");

        assertInstanceOf(AquaticAnimal.class, animal);

        AquaticAnimal aquaticAnimal = (AquaticAnimal) animal;

        assertEquals("Fish", aquaticAnimal.getAnimalCategory());
        assertEquals("Weak", aquaticAnimal.getCondition());
        assertEquals(3, aquaticAnimal.getNumberOfAnimals());

        Animal unidentifiedAnimal = parser.parseAnimal("Aquatic Animal", "", "Weak", "1");

        assertInstanceOf(AquaticAnimal.class, unidentifiedAnimal);

        assertEquals("Aquatic Animal", ((AquaticAnimal) unidentifiedAnimal).getAnimalCategory());
    }

    @Test
    void testParseAnimalValidation() {

        Animal animal = parser.parseAnimal("  bIrD  ", "", "Injured", "1");

        assertInstanceOf(Bird.class, animal);

        IllegalArgumentException missingType = assertThrows(IllegalArgumentException.class, () -> parser.parseAnimal("", "", "Injured", "1"));

        assertEquals("Animal type is required.", missingType.getMessage());

        IllegalArgumentException invalidType = assertThrows(IllegalArgumentException.class, () -> parser.parseAnimal("Unknown", "", "Injured", "1"));

        assertEquals("Invalid animal type: Unknown", invalidType.getMessage());

        IllegalArgumentException invalidNumber = assertThrows(IllegalArgumentException.class, () -> parser.parseAnimal("Bird", "", "Injured", "abc"));

        assertEquals("Invalid Number of animals: abc", invalidNumber.getMessage());
    }

    @Test
    void testParseList() {

        List<String> result = parser.parseList("Swimming | Climbing | First Aid");

        assertEquals(3, result.size());
        assertEquals("Swimming", result.get(0));
        assertEquals("Climbing", result.get(1));
        assertEquals("First Aid", result.get(2));

        assertTrue(parser.parseList("").isEmpty());
        assertTrue(parser.parseList(null).isEmpty());

        List<String> resultWithEmptyItems = parser.parseList("Swimming ||  | Climbing | ");

        assertEquals(2, resultWithEmptyItems.size());
        assertEquals("Swimming", resultWithEmptyItems.get(0));
        assertEquals("Climbing", resultWithEmptyItems.get(1));
    }

    //incidents
    private String[] createIncidentRow() {
        return new String[]{"INC001", "Bird", "", "Injured", "2", "Kandy", "yes", "Swimming | First Aid", "Test Reporter", "0771234567", "RC001", "Test Coordinator", "0711234567", "UNASSESSED", "PENDING_ASSIGNMENT", ""};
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

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> parser.parseIncident(row));

        assertEquals("Incomplete coordinator information.", exception.getMessage());
    }

    @Test
    void testParseIncidentValidation() {

        String[] invalidColumnRow = new String[]{"INC001", "Bird"};

        IllegalArgumentException columnException = assertThrows(IllegalArgumentException.class, () -> parser.parseIncident(invalidColumnRow));

        assertEquals("Invalid Incident CSV row. Expected 16 columns.", columnException.getMessage());

        String[] invalidBooleanRow = createIncidentRow();

        invalidBooleanRow[6] = "maybe";

        IllegalArgumentException booleanException = assertThrows(IllegalArgumentException.class, () -> parser.parseIncident(invalidBooleanRow));

        assertEquals("Invalid immediate danger value: maybe", booleanException.getMessage());
    }
}
