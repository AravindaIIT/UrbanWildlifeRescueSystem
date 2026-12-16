package model;

public abstract class Animal {

    private String condition;
    private int numberOfAnimals;

    public Animal(String condition, int numberOfAnimals) {
        setCondition(condition);
        setNumberOfAnimals(numberOfAnimals);
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        if (condition == null || condition.isBlank()) {
            throw new IllegalArgumentException("Animal condition is required.");
        }

        this.condition = condition.trim();
    }

    public int getNumberOfAnimals() {
        return numberOfAnimals;
    }

    public void setNumberOfAnimals(int numberOfAnimals) {
        if (numberOfAnimals == 0 || numberOfAnimals < -1) {
            throw new IllegalArgumentException("Number of animals must be positive or -1 if unknown.");
        }

        this.numberOfAnimals = numberOfAnimals;
    }

    public abstract String getAnimalType();
}
