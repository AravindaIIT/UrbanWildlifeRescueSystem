package model;

public class Mammal extends Animal {

    public Mammal(String condition, int numberOfAnimals) {
        super(condition, numberOfAnimals);
    }

    @Override
    public String getAnimalType() {
        return "Mammal";
    }
}
