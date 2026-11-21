package dentalclinic.model.clinical;

import java.time.LocalDate;

public class Cleaning extends Treatment{

    // Fixed clinic rates (private constants)
    private static final double BASE_PRICE = 800.00;
    private static final double DEEP_CLEANING_SURCHARGE = 700.00;

    private boolean deepCleaning;

    // Constructor 1: without notes
    public Cleaning(int treatmentID, String treatmentName, LocalDate treatmentDate,
                    String treatmentDescription, boolean deepCleaning) {
        super(treatmentID, treatmentName, treatmentDate, treatmentDescription);
        this.deepCleaning = deepCleaning;
    }

    // Constructor 2: with notes
    public Cleaning(int treatmentID, String treatmentName, LocalDate treatmentDate,
                    String treatmentDescription, boolean deepCleaning, String notes) {
        super(treatmentID, treatmentName, treatmentDate, treatmentDescription, notes);
        this.deepCleaning = deepCleaning;
    }

    @Override
    public double computeCost(){
        double cost = BASE_PRICE;
        if (deepCleaning){
            cost += DEEP_CLEANING_SURCHARGE;
        }

        return cost;
    }

    @Override
    public String getTypename(){
        return "Cleaning";
    }

    // GETTERS
    public boolean isDeepCleaning() {
        return deepCleaning;
    }


    // SETTERS
    public void setDeepCleaning(boolean deepCleaning) {
        this.deepCleaning = deepCleaning;
    }










}
