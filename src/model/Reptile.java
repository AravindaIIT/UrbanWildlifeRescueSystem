package model;

public class Reptile extends Animal {

    public Reptile(String condition, int numberOfAnimals) {
        super(condition, numberOfAnimals);
    }

    @Override
    public String getAnimalType() {
        return "Reptile";
    }
}
