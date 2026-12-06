package dentalclinic.model.clinical;

import dentalclinic.model.enums.ExtractionCategory;
import dentalclinic.model.enums.ToothCondition;
import dentalclinic.model.enums.TreatmentStatus;

import java.time.LocalDate;

public class Extraction extends Treatment {

    private ExtractionCategory extractionCategory;
    private int extraAnesthesiaCount;
    private boolean requiresSuturing;

    // Constructor 1: without notes
    public Extraction(int treatmentID, String treatmentName, LocalDate treatmentDate,
                      String treatmentDescription, ExtractionCategory extractionCategory,
                      int extraAnesthesiaCount, boolean requiresSuturing) {
        this(treatmentID, treatmentName, treatmentDate, treatmentDescription, "",
                extractionCategory, extraAnesthesiaCount, requiresSuturing);
    }

    // Constructor 2: with notes
    public Extraction(int treatmentID, String treatmentName, LocalDate treatmentDate,
                      String treatmentDescription, String notes,
                      ExtractionCategory extractionCategory, int extraAnesthesiaCount,
                      boolean requiresSuturing) {
        super(treatmentID, treatmentName, treatmentDate, treatmentDescription, notes);
        if (extractionCategory == null) {
            throw new IllegalArgumentException("Extraction category is required.");
        }

        if (extraAnesthesiaCount < 0) {
            throw new IllegalArgumentException("Extra anesthesia count cannot be negative.");
        }

        this.extractionCategory = extractionCategory;
        this.extraAnesthesiaCount = extraAnesthesiaCount;
        this.requiresSuturing = requiresSuturing;
    }

    // Association with Tooth via method parameter
    public void performExtraction(Tooth targetTooth) {
        if (targetTooth == null) {
            throw new IllegalArgumentException("Target tooth is required for extraction.");
        }

        // Check if a tooth is already extracted
        if (targetTooth.getToothCondition() == ToothCondition.MISSING){
            throw new IllegalArgumentException("This tooth has already been extracted.");
        }

        targetTooth.setToothCondition(ToothCondition.MISSING);
        setTreatmentStatus(TreatmentStatus.COMPLETED);
    }

    @Override
    public void perform(Tooth tooth){
        performExtraction(tooth);
    }

    @Override
    public double computeCost() {
        double base = 0;

        switch (extractionCategory) {
            case SIMPLE_ANTERIOR:
                base = 800.0;
                break;
            case SIMPLE_POSTERIOR:
                base = 1000.0;
                break;
            case SIMPLE_THIRD_MOLAR:
                base = 2500.0;
                break;
            case COMPLICATED_NO_BONE_REDUCTION:
                base = 1500.0;
                break;
            case COMPLICATED_WITH_BONE_REDUCTION:
                base = 2500.0;
                break;
            default:
                throw new IllegalArgumentException("Unknown extraction category");
        }

        // Each extra anesthesia costs 200, and suturing costs 500
        double total = base + (extraAnesthesiaCount * 200.0);

        if (requiresSuturing) {
            total += 500.0;
        }
        return total;
    }

    @Override
    public String getTypeName() {
        return "Extraction";
    }

    @Override
    // Provides the extraction specific attribute values in their corresponding database column positions
    public Object[] getSubtypeColumnValues() {
        Object[] values = new Object[SUBTYPE_COLUMN_COUNT];
        values[4] = extractionCategory.name();
        values[5] = extraAnesthesiaCount;
        values[6] = requiresSuturing;
        return values;
    }

    // GETTER
    public ExtractionCategory getExtractionCategory() {
        return extractionCategory;
    }

    public boolean isSuturingRequired() {
        return requiresSuturing;
    }

    public int getExtraAnesthesiaCount() {
        return extraAnesthesiaCount;
    }

    // SETTER
    public void setExtractionCategory(ExtractionCategory extractionCategory) {
        if (extractionCategory == null) {
            throw new IllegalArgumentException("Extraction category is required.");
        }
        this.extractionCategory = extractionCategory;
    }

    public void setRequiresSuturing(boolean requiresSuturing) {
        this.requiresSuturing = requiresSuturing;
    }

    public void setExtraAnesthesiaCount(int extraAnesthesiaCount) {
        if (extraAnesthesiaCount < 0) {
            throw new IllegalArgumentException("Extra anesthesia count cannot be negative");
        }

        this.extraAnesthesiaCount = extraAnesthesiaCount;
    }
}