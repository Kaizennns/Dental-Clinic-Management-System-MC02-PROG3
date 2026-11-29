package dentalclinic.view.dialog;

import dentalclinic.model.enums.AppointmentStatus;   // CHANGED (new import)
import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class AppointmentDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private ComboBox<String> patientBox;
    private ComboBox<String> dentistBox;
    private ComboBox<String> staffBox;
    private DatePicker appointmentDatePicker;
    private ComboBox<String> startTimeBox;
    private ComboBox<String> endTimeBox;
    private TextField reasonForVisitField;
    private ComboBox<String> appointmentStatusBox;
    private TextArea notesArea;

    public AppointmentDialog() {
        setTitle("Schedule Appointment");
        setHeaderText("Choose the patient, dentist and time for the visit");

        saveBtnType = new ButtonType("Save Appointment", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select patient");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        dentistBox = new ComboBox<>();
        dentistBox.setPromptText("Select dentist");
        dentistBox.setMaxWidth(Double.MAX_VALUE);

        staffBox = new ComboBox<>();
        staffBox.setPromptText("Select clinic staff");
        staffBox.setMaxWidth(Double.MAX_VALUE);

        appointmentDatePicker = new DatePicker();
        appointmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Same time format as RescheduleDialog, e.g. "09:00 AM"
        startTimeBox = UiStyle.timeBox("Start time");
        endTimeBox = UiStyle.timeBox("End time");

        reasonForVisitField = new TextField();
        reasonForVisitField.setPromptText("Reason for visit");

        appointmentStatusBox = new ComboBox<>();
        // CHANGED: options come straight from the enum, so the UI and the database can never disagree
        for (AppointmentStatus status : AppointmentStatus.values()) {
            appointmentStatusBox.getItems().add(status.name());
        }
        appointmentStatusBox.setValue(AppointmentStatus.SCHEDULED.name());
        appointmentStatusBox.setMaxWidth(Double.MAX_VALUE);

        notesArea = new TextArea();
        notesArea.setPromptText("Appointment notes...");
        notesArea.setPrefRowCount(2);

        UiStyle.addRow(grid, 0, "Patient *:", patientBox);
        UiStyle.addRow(grid, 1, "Dentist *:", dentistBox);
        UiStyle.addRow(grid, 2, "Clinic Staff:", staffBox);
        UiStyle.addRow(grid, 3, "Appointment Date *:", appointmentDatePicker);
        UiStyle.addRow(grid, 4, "Start Time *:", startTimeBox);
        UiStyle.addRow(grid, 5, "End Time *:", endTimeBox);
        UiStyle.addRow(grid, 6, "Reason for Visit *:", reasonForVisitField);
        UiStyle.addRow(grid, 7, "Status *:", appointmentStatusBox);
        UiStyle.addRow(grid, 8, "Notes:", notesArea);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    // True when both times are picked and the end is after the start
    public boolean hasValidTimeRange() {
        return UiStyle.isValidTimeRange(startTimeBox.getValue(), endTimeBox.getValue());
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
    public ComboBox<String> getStaffBox() {
        return staffBox; }
    public DatePicker getAppointmentDatePicker() {
        return appointmentDatePicker;
    }
    public ComboBox<String> getStartTimeBox() {
        return startTimeBox;
    }
    public ComboBox<String> getEndTimeBox() {
        return endTimeBox;
    }
    public TextField getReasonForVisitField() {
        return reasonForVisitField;
    }
    public ComboBox<String> getAppointmentStatusBox() {
        return appointmentStatusBox;
    }
    public TextArea getNotesArea() {
        return notesArea;
    }
}