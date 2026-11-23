package dentalclinic.model.clinical;

import java.time.LocalDate;

public class Extraction extends Treatment {

    // Fixed clinic rates (private constants). Replace these with your clinic's real prices.
    private static final double BASE_PRICE = 1500.00;               // simple extraction
    private static final double SURGICAL_SURCHARGE = 2500.00;       // added when the extraction is surgical

    private boolean surgical;

    // CONSTRUCTOR
    public Extraction (int treatmentID, String treatmentName, LocalDate treatmentDate,
            String treatmentDescription, String notes, boolean surgical){
        super(treatmentID, treatmentName, treatmentDate, treatmentDescription, notes);
        this.surgical = surgical;
    }


    // CONSTRUCTOR (without notes)
    public Extraction (int treatmentID, String treatmentName, LocalDate treatmentDate,
                       String treatmentDescription, boolean surgical){
        super(treatmentID, treatmentName, treatmentDate, treatmentDescription);
        this.surgical = surgical;
    }


    @Override
    public double computeCost(){
        double cost = BASE_PRICE;

        if (surgical) {
            cost += SURGICAL_SURCHARGE;
        }

        return cost;
    }

    @Override
    public String getTypeName(){
        return "Extraction";
    }

    // GETTER
    public boolean isSurgical(){
        return surgical;
    }

    // SETTER
    public void setSurgical(){
        this.surgical = surgical;
    }


}
