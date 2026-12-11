package service;

import model.RescueIncident;
import model.IncidentPriority;

public class IncidentPriorityCalculator {

    public IncidentPriority calculatePriority(RescueIncident incident) {

        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        int score = 0;

        // immediate danger
        if (incident.isImmediateDanger()) {
            score += 3;
        }

        // Evaluate number of animals
        int numberOfAnimals = incident.getAnimal().getNumberOfAnimals();

        if (numberOfAnimals >= 5) {
            score += 2;
        } else if (numberOfAnimals >= 2) {
            score += 1;
        }

        // Determine final priority
        if (score >= 5) {
            return IncidentPriority.CRITICAL;
        } else if (score >= 4) {
            return IncidentPriority.HIGH;
        } else if (score >= 2) {
            return IncidentPriority.MEDIUM;
        } else {
            return IncidentPriority.LOW;
        }
    }

    // update incident priority for the object
    public void assessIncident(RescueIncident incident) {
        IncidentPriority priority = calculatePriority(incident);
        incident.setPriority(priority);
    }
}
