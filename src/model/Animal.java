package model;

public class Animal {

    private String condition;
    private int numberOfAnimals;

    public Animal(String condition, int numberOfAnimals) {
        this.condition = condition;
        this.numberOfAnimals = numberOfAnimals;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public int getNumberOfAnimals() {
        return numberOfAnimals;
    }

    public void setNumberOfAnimals(int numberOfAnimals) {
        this.numberOfAnimals = numberOfAnimals;
    }

    public abstract String getAnimalType();
}
