package model;

public abstract class OrganisationStaff extends User {

    private String staffId;

    public OrganisationStaff(String staffId, String name, String contactNumber) {
        super(name, contactNumber);
        setStaffId(staffId);
    }

    public String getStaffId() {
        return staffId;
    }

    private void setStaffId(String staffId) {
        if (staffId == null || staffId.isBlank()) {
            throw new IllegalArgumentException("Staff ID is required.");
        }

        this.staffId = staffId.trim();
    }
}
