package parser;

import model.*;

import java.util.ArrayList;
import java.util.List;

public class Parser {

    // columns in incident file
    private static final int INCIDENT_ID = 0;
    private static final int ANIMAL_TYPE = 1;
    private static final int ANIMAL_CATEGORY = 2;
    private static final int ANIMAL_CONDITION = 3;
    private static final int NUMBER_OF_ANIMALS = 4;
    private static final int LOCATION = 5;
    private static final int IMMEDIATE_DANGER = 6;
    private static final int SPECIAL_REQUIREMENTS = 7;
    private static final int REPORTER_NAME = 8;
    private static final int REPORTER_CONTACT = 9;
    private static final int RECORDED_BY_STAFF_ID = 10;
    private static final int RECORDED_BY_NAME = 11;
    private static final int RECORDED_BY_CONTACT = 12;
    private static final int PRIORITY = 13;
    private static final int INCIDENT_STATUS = 14;
    private static final int ASSIGNED_TEAM_ID = 15;

    // columns in rescue team file
    private static final int TEAM_ID = 0;
    private static final int TEAM_NAME = 1;
    private static final int SUPPORTED_ANIMAL_TYPES = 2;
    private static final int RESCUE_SKILLS = 3;
    private static final int AVAILABLE_EQUIPMENT = 4;
    private static final int TEAM_STATUS = 5;
    private static final int CURRENT_WORKLOAD = 6;
    private static final int MAX_SIMULTANEOUS_INCIDENTS = 7;

    // // columns in team member file
    private static final int STAFF_ID = 0;
    private static final int MEMBER_NAME = 1;
    private static final int CONTACT_NUMBER = 2;
    private static final int MEMBER_TEAM_ID = 3;


    // Creates a RescueIncident
    public RescueIncident parseIncident(String[] row) {

        validateColumnCount(row, 16, "Incident");

        Animal animal = parseAnimal(
                row[ANIMAL_TYPE],
                row[ANIMAL_CATEGORY],
                row[ANIMAL_CONDITION],
                row[NUMBER_OF_ANIMALS]
        );

        List<String> specialRequirements =
                parseList(row[SPECIAL_REQUIREMENTS]);

        User reporter = new User(
                row[REPORTER_NAME].trim(),
                row[REPORTER_CONTACT].trim()
        );

        // Create recordedBy -> RescueCoordinator
        OrganisationStaff recordedBy = null;

        String staffId = row[RECORDED_BY_STAFF_ID].trim();
        String staffName = row[RECORDED_BY_NAME].trim();
        String staffContact = row[RECORDED_BY_CONTACT].trim();

        if (!staffId.isEmpty()
                || !staffName.isEmpty()
                || !staffContact.isEmpty()) {

            if (staffId.isEmpty()
                    || staffName.isEmpty()
                    || staffContact.isEmpty()) {
                throw new IllegalArgumentException(
                        "Incomplete coordinator information."
                );
            }

            recordedBy = new RescueCoordinator(
                    staffId,
                    staffName,
                    staffContact
            );
        }

        RescueIncident incident = new RescueIncident(
                row[INCIDENT_ID].trim(),
                animal,
                row[LOCATION].trim(),
                parseBoolean(row[IMMEDIATE_DANGER]),
                specialRequirements,
                reporter,
                recordedBy
        );

        // Restore the saved incident information
        incident.setPriority(
                parseEnum(row[PRIORITY], IncidentPriority.class)
        );

        incident.setStatus(
                parseEnum(row[INCIDENT_STATUS], IncidentStatus.class)
        );

        String assignedTeamId = row[ASSIGNED_TEAM_ID].trim();

        if (!assignedTeamId.isEmpty()) {
            incident.setAssignedTeamId(assignedTeamId);
        }

        return incident;
    }


    // Creates the Animal subclass
    public Animal parseAnimal(
            String animalType,
            String animalCategory,
            String condition,
            String numberOfAnimals) {

        if (animalType == null || animalType.trim().isEmpty()) {
            throw new IllegalArgumentException("Animal type is required.");
        }

        String type = normalizeForComparison(animalType);

        int animalCount = parseInteger(numberOfAnimals, "Number of animals");

        Animal animal;

        if (type.equals("bird")) {
            animal = new Bird(condition.trim(), animalCount);

        } else if (type.equals("mammal")) {
            animal = new Mammal(condition.trim(), animalCount);

        } else if (type.equals("reptile")) {
            animal = new Reptile(condition.trim(), animalCount);

        } else if (type.equals("aquaticanimal")) {
            if (animalCategory == null || animalCategory.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Animal category is required for aquatic animals."
                );
            }

            AquaticAnimal aquaticAnimal =
                    new AquaticAnimal(condition.trim(), animalCount);

            aquaticAnimal.setAnimalCategory(animalCategory.trim());

            animal = aquaticAnimal;

        } else {
            throw new IllegalArgumentException(
                    "Invalid animal type: " + animalType
            );
        }

        return animal;
    }


    // Creates a RescueTeam
    public RescueTeam parseRescueTeam(String[] row) {

        validateColumnCount(row, 8, "Rescue team");

        List<String> supportedAnimalTypes =
                parseList(row[SUPPORTED_ANIMAL_TYPES]);

        List<String> rescueSkills =
                parseList(row[RESCUE_SKILLS]);

        List<String> availableEquipment =
                parseList(row[AVAILABLE_EQUIPMENT]);

        // Create teamMembers
        List<RescueTeamMember> teamMembers = new ArrayList<>();

        int maximumIncidents = parseInteger(
                row[MAX_SIMULTANEOUS_INCIDENTS],
                "Maximum simultaneous incidents"
        );

        RescueTeam team = new RescueTeam(
                row[TEAM_ID].trim(),
                row[TEAM_NAME].trim(),
                teamMembers,
                supportedAnimalTypes,
                rescueSkills,
                availableEquipment,
                maximumIncidents
        );


        team.setStatus(
                parseEnum(row[TEAM_STATUS], TeamStatus.class)
        );

        int currentWorkload = parseInteger(
                row[CURRENT_WORKLOAD],
                "Current workload"
        );

        team.setCurrentWorkload(currentWorkload);

        return team;
    }


    // Creates a RescueTeamMember
    public RescueTeamMember parseTeamMember(String[] row) {

        validateColumnCount(row, 4, "Team member");

        RescueTeamMember member = new RescueTeamMember(
                row[STAFF_ID].trim(),
                row[MEMBER_NAME].trim(),
                row[CONTACT_NUMBER].trim()
        );

        return member;
    }


    // Converts raw record values into a List
    public List<String> parseList(String value) {

        List<String> values = new ArrayList<>();

        if (value == null || value.trim().isEmpty()) {
            return values;
        }

        String[] items = value.split("\\|");

        for (String item : items) {

            String cleanedItem = item.trim();

            if (!cleanedItem.isEmpty()) {
                values.add(cleanedItem);
            }
        }

        return values;
    }


    // String -> Integer conversion
    private int parseInteger(String value, String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        try {
            return Integer.parseInt(value.trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Invalid " + fieldName + ": " + value
            );
        }
    }


    // String -> Boolean conversion
    private boolean parseBoolean(String value) {
        if (value == null) {
            throw new IllegalArgumentException(
                    "Immediate danger value is required."
            );
        }
        String cleanedValue = value.trim();

        if (cleanedValue.equalsIgnoreCase("true")
                || cleanedValue.equalsIgnoreCase("yes")) {

            return true;
        }

        if (cleanedValue.equalsIgnoreCase("false")
                || cleanedValue.equalsIgnoreCase("no")) {

            return false;
        }

        throw new IllegalArgumentException(
                "Invalid immediate danger value: " + value
        );
    }


    // String -> enum conversion
    private <T extends Enum<T>> T parseEnum(
            String value,
            Class<T> enumType) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    enumType.getSimpleName() + " value is required."
            );
        }
        String cleanedValue = normalizeForComparison(value);

        for (T enumConstant : enumType.getEnumConstants()) {

            String enumValue = normalizeForComparison(enumConstant.name());

            if (cleanedValue.equals(enumValue)) {
                return enumConstant;
            }
        }

        throw new IllegalArgumentException(
                "Invalid " + enumType.getSimpleName() + " value: " + value
        );
    }


    // Check with expected number of coloumns
    private void validateColumnCount(String[] row, int expectedCount, String recordType) {

        if (row == null || row.length != expectedCount) {
            throw new IllegalArgumentException(
                    "Invalid " + recordType
                            + " CSV row. Expected "
                            + expectedCount + " columns."
            );
        }
    }

    private String normalizeForComparison(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("\\s+", "").toLowerCase();
    }
}
