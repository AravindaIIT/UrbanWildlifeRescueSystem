package parser;

// Converts RescueIncident objects into CSV rows for saving
// Kept separate from Parser, which converts CSV rows into Java objects

import model.Animal;
import model.AquaticAnimal;
import model.Bird;
import model.Mammal;
import model.OrganisationStaff;
import model.Reptile;
import model.RescueIncident;
import model.User;

public class IncidentCSVMapper {

    // Converts an incident object into a CSV row
    public String[] toCSVRow(RescueIncident incident) {

        if (incident == null) {
            throw new IllegalArgumentException(
                    "Incident cannot be null."
            );
        }

        String[] row = new String[16];

        Animal animal = incident.getAnimal();

        String animalType;
        String animalCategory = "";

        if (animal instanceof AquaticAnimal) {

            animalType = "Aquatic Animal";

            animalCategory =
                    ((AquaticAnimal) animal).getAnimalCategory();

        } else if (animal instanceof Bird) {

            animalType = "Bird";

        } else if (animal instanceof Mammal) {

            animalType = "Mammal";

        } else if (animal instanceof Reptile) {

            animalType = "Reptile";

        } else {
            throw new IllegalArgumentException(
                    "Unsupported animal type."
            );
        }

        User reporter = incident.getReporter();
        OrganisationStaff recordedBy = incident.getRecordedBy();

        row[0] = incident.getIncidentId();
        row[1] = animalType;
        row[2] = animalCategory;
        row[3] = animal.getCondition();
        row[4] = String.valueOf(animal.getNumberOfAnimals());
        row[5] = incident.getLocation();
        row[6] = String.valueOf(incident.isImmediateDanger());

        row[7] = String.join(
                "|",
                incident.getSpecialRequirements()
        );

        row[8] = reporter.getName();
        row[9] = reporter.getContactNumber();

        if (recordedBy == null) {
            row[10] = "";
            row[11] = "";
            row[12] = "";
        } else {
            row[10] = recordedBy.getStaffId();
            row[11] = recordedBy.getName();
            row[12] = recordedBy.getContactNumber();
        }

        row[13] = incident.getPriority().name();
        row[14] = incident.getStatus().name();

        String assignedTeamId = incident.getAssignedTeamId();

        if (assignedTeamId == null) {
            row[15] = "";
        } else {
            row[15] = assignedTeamId;
        }

        return row;
    }
}
