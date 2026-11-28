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
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    // Overloaded Constructor for editing an existing Dental Record
    public AddDentalRecordDialog(DentalRecord record) {
        setTitle("Edit Dental Record");
        setHeaderText("Update Clinical Visit Record");

        saveBtnType = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
        populateFields(record);
    }

    private void populateFields(DentalRecord record) {
        if (record == null) {
            return;
        }

        // Lock patient so an existing visit record isn't reassigned to another patient
        if (record.getPatient() != null) {
            String patientName = record.getPatient().getFirstName() + " " + record.getPatient().getLastName();
            patientBox.setValue(patientName);
        }
        patientBox.setDisable(true);

        if (record.getDentist() != null) {
            String dentistName = "Dr. " + record.getDentist().getFirstName() + " " + record.getDentist().getLastName();
            dentistBox.setValue(dentistName);
        }

        bloodPressureField.setText(record.getBloodPressure());

        if (record.getVisitType() != null) {
            visitTypeBox.setValue(formatVisitType(record.getVisitType()));
        }

        clinicalNotesArea.setText(record.getClinicalNotes());
    }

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

    private void buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.setStyle("-fx-background-color: #F6F4EF;");

        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select patient");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        dentistBox = new ComboBox<>();
        dentistBox.setPromptText("Select dentist");
        dentistBox.setMaxWidth(Double.MAX_VALUE);

        bloodPressureField = new TextField();
        bloodPressureField.setPromptText("120/80 mmHg");

        visitTypeBox = new ComboBox<>();
        visitTypeBox.getItems().addAll("Consultation", "Check-up", "Cleaning", "Treatment", "Follow-Up");
        visitTypeBox.setValue("Consultation");
        visitTypeBox.setMaxWidth(Double.MAX_VALUE);

        clinicalNotesArea = new TextArea();
        clinicalNotesArea.setPromptText("Clinical observations, vitals, and exam notes");
        clinicalNotesArea.setPrefRowCount(3);

        grid.add(new Label("Patient *:"), 0, 0);        grid.add(patientBox, 1, 0);
        grid.add(new Label("Dentist *:"), 0, 1);        grid.add(dentistBox, 1, 1);
        grid.add(new Label("Blood Pressure:"), 0, 2);   grid.add(bloodPressureField, 1, 2);
        grid.add(new Label("Visit Type *:"), 0, 3);     grid.add(visitTypeBox, 1, 3);
        grid.add(new Label("Clinical Notes:"), 0, 4);   grid.add(clinicalNotesArea, 1, 4);

        getDialogPane().setContent(grid);

        Button cancelBtn = (Button) getDialogPane().lookupButton(ButtonType.CANCEL);
        if (cancelBtn != null) {
            cancelBtn.setStyle(UiStyle.SECONDARY);
        }
        Button saveBtn = (Button) getDialogPane().lookupButton(saveBtnType);
        if (saveBtn != null) {
            saveBtn.setStyle(UiStyle.PRIMARY);
        }
    }

    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }
    public ComboBox<String> getPatientBox() {
        return patientBox;
    }
    public ComboBox<String> getDentistBox() {
        return dentistBox;
    }
    public TextField getBloodPressureField() {
        return bloodPressureField;
    }
    public ComboBox<String> getVisitTypeBox() {
        return visitTypeBox;
    }
    public TextArea getClinicalNotesArea() {
        return clinicalNotesArea;
    }
}