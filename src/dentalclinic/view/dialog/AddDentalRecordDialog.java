package dentalclinic.view.dialog;

import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.VisitType;
import dentalclinic.view.UiStyle;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class AddDentalRecordDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private ComboBox<String> patientBox;
    private ComboBox<String> dentistBox;
    private TextField bloodPressureField;
    private ComboBox<String> visitTypeBox;
    private TextArea clinicalNotesArea;

    // Constructor for creating a new Dental Record
    public AddDentalRecordDialog() {
        setTitle("Add Dental Record");
        setHeaderText("New Clinical Visit Record");

        saveBtnType = new ButtonType("Save Record", ButtonBar.ButtonData.OK_DONE);

        // Adds the cancel and save buttons to the dialog
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildDentalRecordForm(); // Creates and arranges the input fields in the dialog
    }

    // Overloaded Constructor for editing an existing Dental Record
    public AddDentalRecordDialog(DentalRecord record) {
        setTitle("Edit Dental Record");
        setHeaderText("Update Clinical Visit Record");

        // Creates the Save changes button with an OK_DONE button role
        saveBtnType = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);

        // Adds the cancel and save changes button the the dialog
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildDentalRecordForm(); // Creates and arranges the input fields in the dialog

        populateFields(record); // Fills the input fields with the existing dental record information
    }

    // Populates the input fields with the information of an existing Dental Record
    private void populateFields(DentalRecord record) {
        // Stops the method if no Dental Record was provided
        if (record == null) {
            return;
        }

        // Lock patient so an existing visit record isn't reassigned to another patient
        if (record.getPatient() != null) {
            String patientName = record.getPatient().getFirstName() + " " + record.getPatient().getLastName();
            patientBox.setValue(patientName); // Displays the patients name in the Dropdown list ComboBox
        }
        patientBox.setDisable(true); // Prevents the patient selection from being changed

        // Displays the dentist's name if a dentist is assigned to the record
        if (record.getDentist() != null) {
            String dentistName = "Dr. " + record.getDentist().getFirstName() + " " + record.getDentist().getLastName();
            dentistBox.setValue(dentistName);
        }

        // Displays the recorded blood pressure
        bloodPressureField.setText(record.getBloodPressure());

        // Sets the visit type in the ComboBox if one is assigned to the record
        if (record.getVisitType() != null) {
            visitTypeBox.setValue(formatVisitType(record.getVisitType()));
        }

        // Displays the existing clinical notes
        clinicalNotesArea.setText(record.getClinicalNotes());
    }

    // Converts a VisitType enum value into a String
    private String formatVisitType(VisitType visitType) {
        switch (visitType) {
            case CONSULTATION:
                return "Consultation";
            case CHECKUP:
                return "Check-up";
            case CLEANING:
                return "Cleaning";
            case TREATMENT:
                return "Treatment";
            case FOLLOW_UP:
                return "Follow-Up";
            default:
                return "Consultation";
        }
    }

    // Creates and arranges the input fields used for adding or editing a Dental Record
    private void buildDentalRecordForm() {
        // GridPane - arranges child nodes into a dynamic grid of rows and values

        GridPane grid = UiStyle.formGrid();

        // Creates the patient selection ComboBox
        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select patient"); // Displays a prompt when no patient is selected
        patientBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the dentist selection ComboBox
        dentistBox = new ComboBox<>();
        dentistBox.setPromptText("Select dentist");
        dentistBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the blood pressure input field
        bloodPressureField = new TextField();
        bloodPressureField.setPromptText("120/80 mmHg"); // Example of blood pressure format

        // Creates the visit type selection dropdown list ComboBox
        visitTypeBox = new ComboBox<>();
        visitTypeBox.getItems().addAll("Consultation", "Check-up", "Cleaning", "Treatment", "Follow-Up");
        visitTypeBox.setValue("Consultation"); // Default value
        visitTypeBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the clinical notes input area
        clinicalNotesArea = new TextArea();
        clinicalNotesArea.setPromptText("Clinical observations, vitals, and exam notes");
        clinicalNotesArea.setPrefRowCount(3);

        // Adds the labels and their corresponding input fields to the GridPane
        // The first number represents the column, while the second number represents the row
        grid.add(new Label("Patient *:"), 0, 0);
        grid.add(patientBox, 1, 0);

        grid.add(new Label("Dentist *:"), 0, 1);
        grid.add(dentistBox, 1, 1);

        grid.add(new Label("Blood Pressure:"), 0, 2);
        grid.add(bloodPressureField, 1, 2);

        grid.add(new Label("Visit Type *:"), 0, 3);
        grid.add(visitTypeBox, 1, 3);

        grid.add(new Label("Clinical Notes:"), 0, 4);
        grid.add(clinicalNotesArea, 1, 4);

        // Sets the GridPane as the main content of the dialog
        getDialogPane().setContent(grid);

        // Retrieves the Cancel button from the dialog and applies the secondary button style
        Button cancelBtn = (Button) getDialogPane().lookupButton(ButtonType.CANCEL);
        if (cancelBtn != null) {
            cancelBtn.setStyle(UiStyle.SECONDARY);
        }

        // Retrieves the Save button from the dialog and applies the primary button style
        Button saveBtn = (Button) getDialogPane().lookupButton(saveBtnType);
        if (saveBtn != null) {
            saveBtn.setStyle(UiStyle.PRIMARY);
        }
    }

    // Returns the custom Save button type
    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    // Returns the Patient selection dropdown list ComboBox
    public ComboBox<String> getPatientBox() {
        return patientBox;
    }

    // Returns the Dentists selection dropdown list ComboBox
    public ComboBox<String> getDentistBox() {
        return dentistBox;
    }

    // Returns the blood pressure input field
    public TextField getBloodPressureField() {
        return bloodPressureField;
    }

    // Returns the visit type drop down selection ComboBox
    public ComboBox<String> getVisitTypeBox() {
        return visitTypeBox;
    }

    // Returns the clinical notes input area
    public TextArea getClinicalNotesArea() {
        return clinicalNotesArea;
    }
}