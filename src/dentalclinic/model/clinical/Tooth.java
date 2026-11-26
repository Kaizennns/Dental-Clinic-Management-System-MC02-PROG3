package dentalclinic.model.clinical;

import dentalclinic.model.enums.ToothCondition;
import dentalclinic.model.enums.ToothType;

public class Tooth {

    private final int toothID;
    private int toothNumber;
    private ToothCondition toothCondition;
    private ToothType toothType;
    private String notes;

    // Constructor 1: without notes
    public Tooth(int toothID, int toothNumber, ToothType toothType) {
        this(toothID, toothNumber, toothType, ""); // run this class's other constructor
    }

    // Constructor 2: with notes
    public Tooth(int toothID, int toothNumber, ToothType toothType, String notes) {
        if (toothID < 0) {
            throw new IllegalArgumentException("Tooth ID cannot be negative.");
        }

        if (toothNumber < 1 || toothNumber > 32) {
            throw new IllegalArgumentException("Tooth number must be between 1 and 32.");
        }

        if (toothType == null) {
            throw new IllegalArgumentException("Tooth type is required.");
        }

        if (notes == null) {
            throw new IllegalArgumentException("Tooth notes cannot be null.");
        }
        this.toothID = toothID;
        this.toothNumber = toothNumber;
        this.toothType = toothType;
        this.toothCondition = ToothCondition.HEALTHY;
        this.notes = notes;
    }

    // ---- Getters ----

    public int getToothID() {
        return toothID;
    }

    public int getToothNumber() {
        return toothNumber;
    }

    public ToothType getToothType() {
        return toothType;
    }

    public ToothCondition getToothCondition() {
        return toothCondition;
    }

    public String getNotes() {
        return notes;
    }

    // ---- Setters ----

    public void setToothNumber(int toothNumber) {
        if (toothNumber < 1 || toothNumber > 32) {
            throw new IllegalArgumentException("Tooth number must be between 1 and 32.");
        }
        this.toothNumber = toothNumber;
    }

    public void setToothType(ToothType toothType) {
        if (toothType == null) {
            throw new IllegalArgumentException("Tooth type is required.");
        }
        this.toothType = toothType;
    }

    public void setToothCondition(ToothCondition toothCondition) {
        if (toothCondition == null) {
            throw new IllegalArgumentException("Tooth condition is required.");
        }
        this.toothCondition = toothCondition;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "Tooth #" + toothNumber + " (" + toothType + ", " + toothCondition + ")";
    }

    public boolean isHealthy() {
        return toothCondition == ToothCondition.HEALTHY;
    }

    public boolean isMissing() {
        return toothCondition == ToothCondition.MISSING;
    }

    public boolean needsTreatment() {
        return toothCondition == ToothCondition.DECAYED;
    }

    // Universal numbering: 1-8 upper right, 9-16 upper left, 17-24 lower left,
    // 25-32 lower right
    public String getQuadrant() {
        if (toothNumber <= 8) {
            return "Upper right";
        } else if (toothNumber <= 16) {
            return "Upper left";
        } else if (toothNumber <= 24) {
            return "Lower left";
        }
        return "Lower right";
    }

}
