package model;

public class AquaticAnimal extends Animal{

    private String animalCategory;

    public AquaticAnimal(String condition, int numberOfAnimals) {
        super(condition, numberOfAnimals);
        this.animalCategory = "Aquatic Animal";
    }

    public String getAnimalCategory() {
        return animalCategory;
    }

    public void setAnimalCategory(String animalCategory) {
        if (animalCategory == null || animalCategory.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Animal category cannot be empty"
            );
        }

        this.animalCategory = animalCategory;
    }

    @Override
    public String getAnimalType() {
        return animalCategory;
    }
}
