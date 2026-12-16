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

        String cleanedNumber = contactNumber.trim();

        if (!cleanedNumber.matches("\\+?[0-9\\s-]+")) {
            throw new IllegalArgumentException("Contact number must contain only digits, spaces, hyphens, and an optional leading +.");
        }

        String digitsOnly = cleanedNumber.replaceAll("[\\s-]", "");
        digitsOnly = digitsOnly.replaceFirst("^\\+", "");

        if (digitsOnly.length() < 9 || digitsOnly.length() > 15) {
            throw new IllegalArgumentException("Contact number must contain between 9 and 15 digits.");
        }

        this.contactNumber = cleanedNumber;
    }
}
