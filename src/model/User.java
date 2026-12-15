package model;

public class User {

    private String name;
    private String contactNumber;

    public User(String name, String contactNumber) {
        setName(name);
        setContactNumber(contactNumber);
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }

        this.name = name.trim();
    }

    public void setContactNumber(String contactNumber) {
        if (contactNumber == null || contactNumber.isBlank()) {
            throw new IllegalArgumentException("Contact number is required.");
        }

        this.contactNumber = contactNumber.trim();
    }
}
