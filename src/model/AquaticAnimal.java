package model;

public class AquaticAnimal extends Animal {

    private String animalCategory;

    public AquaticAnimal(String condition, int numberOfAnimals) {
        super(condition, numberOfAnimals);
        this.animalCategory = "Aquatic Animal";
    }

    public String getAnimalCategory() {
        return animalCategory;
    }

    public void setAnimalCategory(String animalCategory) {
        if (animalCategory == null || animalCategory.isBlank()) {
            throw new IllegalArgumentException("Animal category cannot be empty.");
        }

        this.animalCategory = animalCategory.trim();
    }

    @Override
    public String getAnimalType() {
        return getAnimalCategory();
    }
}
