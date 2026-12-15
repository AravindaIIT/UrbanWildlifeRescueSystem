package parser;

import model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Parser {

    //column indexes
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

    private static final int TEAM_ID = 0;
    private static final int TEAM_NAME = 1;
    private static final int SUPPORTED_ANIMAL_TYPES = 2;
    private static final int RESCUE_SKILLS = 3;
    private static final int AVAILABLE_EQUIPMENT = 4;
    private static final int TEAM_STATUS = 5;
    private static final int CURRENT_WORKLOAD = 6;
    private static final int MAX_SIMULTANEOUS_INCIDENTS = 7;

    private static final int STAFF_ID = 0;
    private static final int MEMBER_NAME = 1;
    private static final int CONTACT_NUMBER = 2;
    private static final int MEMBER_TEAM_ID = 3;

    // Creates a RescueIncident from a CSV row
    public RescueIncident parseIncident(String[] row) {

        validateColumnCount(row, 16, "Incident");

        Animal animal = parseAnimal(row[ANIMAL_TYPE], row[ANIMAL_CATEGORY], row[ANIMAL_CONDITION], row[NUMBER_OF_ANIMALS]);

        List<String> specialRequirements = parseList(row[SPECIAL_REQUIREMENTS]);

        User reporter = new User(requireValue(row[REPORTER_NAME], "Reporter name"), requireValue(row[REPORTER_CONTACT], "Reporter contact"));

        // Create the recording staff member
        String staffId = requireValue(row[RECORDED_BY_STAFF_ID], "Staff ID");

        String staffName = requireValue(row[RECORDED_BY_NAME], "Staff name");

        String staffContact = requireValue(row[RECORDED_BY_CONTACT], "Staff contact");

        OrganisationStaff recordedBy = new RescueCoordinator(staffId, staffName, staffContact);

        RescueIncident incident = new RescueIncident(requireValue(row[INCIDENT_ID], "Incident ID"), animal, requireValue(row[LOCATION], "Location"), parseBoolean(row[IMMEDIATE_DANGER]), specialRequirements, reporter, recordedBy);

        // Restore saved incident information
        incident.setPriority(parseEnum(row[PRIORITY], IncidentPriority.class));

        incident.setStatus(parseEnum(row[INCIDENT_STATUS], IncidentStatus.class));

        String assignedTeamId = row[ASSIGNED_TEAM_ID].trim();

        if (!assignedTeamId.isEmpty()) {
            incident.setAssignedTeamId(assignedTeamId);
        }

        return incident;
    }

    // Creates the Animal subclass
    public Animal parseAnimal(String animalType, String animalCategory, String condition, String numberOfAnimals) {

        String type = normalizeForComparison(requireValue(animalType, "Animal type"));

        String animalCondition = requireValue(condition, "Animal condition");

        int animalCount = parseInteger(numberOfAnimals, "Number of animals");

        if (type.equals("bird")) {
            return new Bird(animalCondition, animalCount);
        }

        if (type.equals("mammal")) {
            return new Mammal(animalCondition, animalCount);
        }

        if (type.equals("reptile")) {
            return new Reptile(animalCondition, animalCount);
        }

        if (type.equals("aquaticanimal")) {

            String category = requireValue(animalCategory, "Animal category");

            AquaticAnimal aquaticAnimal = new AquaticAnimal(animalCondition, animalCount);

            aquaticAnimal.setAnimalCategory(category);

            return aquaticAnimal;
        }

        throw new IllegalArgumentException("Invalid animal type: " + animalType);
    }

    // Creates RescueTeams
    public RescueTeam parseRescueTeam(String[] row) {

        validateColumnCount(row, 8, "Rescue team");

        List<String> supportedAnimalTypes = parseList(row[SUPPORTED_ANIMAL_TYPES]);

        List<String> rescueSkills = parseList(row[RESCUE_SKILLS]);

        List<String> availableEquipment = parseList(row[AVAILABLE_EQUIPMENT]);

        List<RescueTeamMember> teamMembers = new ArrayList<>();

        int maximumIncidents = parseInteger(row[MAX_SIMULTANEOUS_INCIDENTS], "Maximum simultaneous incidents");

        RescueTeam team = new RescueTeam(requireValue(row[TEAM_ID], "Team ID"), requireValue(row[TEAM_NAME], "Team name"), teamMembers, supportedAnimalTypes, rescueSkills, availableEquipment, maximumIncidents);

        team.setStatus(parseEnum(row[TEAM_STATUS], TeamStatus.class));

        int currentWorkload = parseInteger(row[CURRENT_WORKLOAD], "Current workload");

        team.setCurrentWorkload(currentWorkload);

        return team;
    }

    // Creates RescueTeamMembers
    public RescueTeamMember parseTeamMember(String[] row) {

        validateColumnCount(row, 4, "Team member");

        return new RescueTeamMember(requireValue(row[STAFF_ID], "Staff ID"), requireValue(row[MEMBER_NAME], "Member name"), requireValue(row[CONTACT_NUMBER], "Contact number"));
    }

    //Convert string to list
    public List<String> parseList(String value) {

        List<String> values = new ArrayList<>();

        if (isBlank(value)) {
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

    //string -> integer
    private int parseInteger(String value, String fieldName) {

        if (isBlank(value)) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }

        try {
            return Integer.parseInt(value.trim());

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + fieldName + ": " + value, e);
        }
    }

    //string -> boolean
    private boolean parseBoolean(String value) {

        if (isBlank(value)) {
            throw new IllegalArgumentException("Immediate danger value is required.");
        }

        String cleanedValue = value.trim();

        if (cleanedValue.equalsIgnoreCase("true") || cleanedValue.equalsIgnoreCase("yes")) {
            return true;
        }

        if (cleanedValue.equalsIgnoreCase("false") || cleanedValue.equalsIgnoreCase("no")) {
            return false;
        }

        throw new IllegalArgumentException("Invalid immediate danger value: " + value);
    }

    //string -> enum
    private <T extends Enum<T>> T parseEnum(String value, Class<T> enumType) {

        if (isBlank(value)) {
            throw new IllegalArgumentException(enumType.getSimpleName() + " value is required.");
        }

        String cleanedValue = normalizeForComparison(value);

        for (T enumConstant : enumType.getEnumConstants()) {

            if (cleanedValue.equals(normalizeForComparison(enumConstant.name()))) {
                return enumConstant;
            }
        }

        throw new IllegalArgumentException("Invalid " + enumType.getSimpleName() + " value: " + value);
    }

    // Validates the number fields
    private void validateColumnCount(String[] row, int expectedCount, String recordType) {

        if (row == null || row.length != expectedCount) {
            throw new IllegalArgumentException("Invalid " + recordType + " CSV row. Expected " + expectedCount + " columns.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    //handle required value
    private String requireValue(String value, String fieldName) {

        if (isBlank(value)) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }

        return value.trim();
    }

    //case-sensitive comparison return
    private String normalizeForComparison(String value) {

        if (value == null) {
            return "";
        }

        return value.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
    }
}
