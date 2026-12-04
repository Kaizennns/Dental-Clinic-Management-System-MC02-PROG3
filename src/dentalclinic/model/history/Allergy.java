package dentalclinic.model.history;

import dentalclinic.model.enums.Severity;

public class Allergy {

    private final int allergyID;
    private String allergen;
    private Severity severity;
    private String reaction;
    private String notes;

    // CONSTRUCTOR (with notes)
    public Allergy(int allergyID, String allergen, Severity severity,
                   String reaction, String notes) {
        this.allergyID = allergyID;
        setAllergen(allergen);
        setSeverity(severity);
        this.reaction = reaction;
        this.notes = notes;
    }

    // CONSTRUCTOR (without notes)
    public Allergy(int allergyID, String allergen, Severity severity,
                   String reaction) {
        this(allergyID, allergen, severity, reaction, "");
    }

    public boolean isSevere(){
        return severity == Severity.SEVERE;
    }

    // ---- GETTERS ----

    public int getAllergyID() {
        return allergyID;
    }

    public String getAllergen() {
        return allergen;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getReaction() {
        return reaction;
    }

    public String getNotes() {
        return notes;
    }

    // ---- SETTERS (with validation) ----

    public void setAllergen(String allergen) {
        if (allergen == null || allergen.isBlank()) {
            throw new IllegalArgumentException("Allergen is required.");
        }
        this.allergen = allergen.trim();
    }

    public void setSeverity(Severity severity) {
        if (severity == null) {
            throw new IllegalArgumentException("Allergy severity is required.");
        }
        this.severity = severity;
    }

    public void setReaction(String reaction) {
        if (reaction == null){
            this.reaction = "";
        } else {
            this.reaction = reaction.trim();
        }
    }

    public void setNotes(String notes) {
        if (notes == null){
            this.notes = "";
        } else {
            this.notes = notes.trim();
        }
    }

    @Override
    public String toString() {
        return allergen + " (" + severity + ")";
    }


}
