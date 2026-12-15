package model;

public class Bird extends Animal {

    public Bird(String condition, int numberOfAnimals) {
        super(condition, numberOfAnimals);
    }

    @Override
    public String getAnimalType() {
        return "Bird";
    }
}
