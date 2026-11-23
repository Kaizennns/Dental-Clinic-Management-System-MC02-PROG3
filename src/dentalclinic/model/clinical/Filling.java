package dentalclinic.model.clinical;

import dentalclinic.model.enums.FillingMaterial;

import java.time.LocalDate;

public class Filling extends Treatment {

    private static final double BASE_PRICE = 1000.00;
    private static final double EXTRA_SURFACE_PRICE = 500.00;

    private static final int MIN_SURFACES = 1;
    private static final int MAX_SURFACES = 5;

    private FillingMaterial material;
    private int numberOfSurfaces;

    // CONSTRUCTOR (with notes)
    public Filling (int treatmentID, String treatmentName, LocalDate treatmentDate, String treatmentDescription, String notes,
                    FillingMaterial fillingMaterial, int numberOfSurfaces){
        super(treatmentID, treatmentName, treatmentDate, treatmentDescription, notes);
        this.material = fillingMaterial;
        this.numberOfSurfaces = numberOfSurfaces;
    }

    // Constructor (without notes)
    public Filling (int treatmentID, String treatmentName, LocalDate treatmentDate, String treatmentDescription,
                    FillingMaterial fillingMaterial, int numberOfSurfaces){
        super(treatmentID, treatmentName, treatmentDate, treatmentDescription);
        this.material = fillingMaterial;
        this.numberOfSurfaces = numberOfSurfaces;
    }

    @Override
    public double computeCost(){
        return BASE_PRICE + (numberOfSurfaces - 1) * EXTRA_SURFACE_PRICE;
    }

    @Override
    public String getTypeName(){
        return "Filling";
    }

    // GETTERS
    public FillingMaterial getMaterial() {
        return material;
    }

    public int getNumberOfSurfaces() {
        return numberOfSurfaces;
    }

    // SETTERS
    public void setMaterial(FillingMaterial material) {
        if (material == null) {
            throw new IllegalArgumentException("Filling material is required.");
        }
        this.material = material;
    }

    public void setNumberOfSurfaces(int numberOfSurfaces) {
        if (numberOfSurfaces < MIN_SURFACES || numberOfSurfaces > MAX_SURFACES) {
            throw new IllegalArgumentException(
                    "Number of surfaces must be between " + MIN_SURFACES + " and " + MAX_SURFACES + ".");
        }
        this.numberOfSurfaces = numberOfSurfaces;
    }


}
