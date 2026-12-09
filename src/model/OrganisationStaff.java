package model;

public abstract class OrganisationStaff extends User {

    private String staffId;

    public OrganisationStaff(String staffId, String name, String contactNumber) {

        super(name, contactNumber);

        if (staffId == null || staffId.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff ID is required.");
        }

        this.staffId = staffId;
    }

    public String getStaffId() {
        return staffId;
    }
}
