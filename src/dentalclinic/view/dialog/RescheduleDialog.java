
package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class RescheduleDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;

    // Displays the patient and appointment reason, which cannot be edited
    private TextField patientField;
    private TextField reasonField;

    // Input controls for the dentist, staff member, appointment date, time, and notes
    private ComboBox<String> dentistBox;
    private ComboBox<String> staffBox;
    private DatePicker appointmentDatePicker;
    private ComboBox<String> startTimeBox;
    private ComboBox<String> endTimeBox;
    private TextArea notesArea;

    // Creates the rescheduling dialog and initializes its buttons and form
    public RescheduleDialog() {
        setTitle("Reschedule Appointment");
        setHeaderText("Reschedule Existing Appointment");

        // Adds Cancel and Save buttons to the dialog
        saveBtnType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    // Creates and arranges the input controls used to reschedule an appointment
    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        // Patient and reason are shown for reference but cannot be changed
        patientField = new TextField();
        patientField.setEditable(false);
        patientField.setFocusTraversable(false);
        patientField.setStyle("-fx-opacity: 0.7;");

        reasonField = new TextField();
        reasonField.setEditable(false);
        reasonField.setFocusTraversable(false);
        reasonField.setStyle("-fx-opacity: 0.7;");

        // Allows the user to select a different dentist for the appointment
        dentistBox = new ComboBox<>();
        dentistBox.setPromptText("Select dentist");
        dentistBox.setMaxWidth(Double.MAX_VALUE);

        // Allows the user to select the staff member assigned to the appointment
        staffBox = new ComboBox<>();
        staffBox.setPromptText("Select staff");
        staffBox.setMaxWidth(Double.MAX_VALUE);

        // Allows the user to choose the new appointment date
        appointmentDatePicker = new DatePicker();
        appointmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Same time format as AppointmentDialog, e.g. "09:00 AM"
        startTimeBox = UiStyle.timeBox("Start time");
        endTimeBox = UiStyle.timeBox("End time");

        // Accepts additional notes about the rescheduled appointment
        notesArea = new TextArea();
        notesArea.setPromptText("Notes");
        notesArea.setPrefRowCount(2);

        // Adds each input control to the form with its corresponding label
        UiStyle.addRow(grid, 0, "Patient:", patientField);
        UiStyle.addRow(grid, 1, "Reason:", reasonField);
        UiStyle.addRow(grid, 2, "Dentist *:", dentistBox);
        UiStyle.addRow(grid, 3, "Staff:", staffBox);
        UiStyle.addRow(grid, 4, "Date *:", appointmentDatePicker);
        UiStyle.addRow(grid, 5, "Start time *:", startTimeBox);
        UiStyle.addRow(grid, 6, "End time *:", endTimeBox);
        UiStyle.addRow(grid, 7, "Notes:", notesArea);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Checks whether both times are selected and the end time is later than the start time
    public boolean hasValidTimeRange() {
        return UiStyle.isValidTimeRange(startTimeBox.getValue(), endTimeBox.getValue());
    }

    // --- GETTERS ---

    // Returns the Save button type so the controller can identify when it is clicked.
    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    // Returns the patient and reason fields
    public TextField getPatientField() {
        return patientField;
    }

    public TextField getReasonField() {
        return reasonField;
    }

    // Returns the controls used to select the dentist, staff member, date, and time
    public ComboBox<String> getDentistBox() {
        return dentistBox;
    }

    public ComboBox<String> getStaffBox() {
        return staffBox;
    }

    public DatePicker getAppointmentDatePicker() {
        return appointmentDatePicker;
    }

    public ComboBox<String> getStartTimeBox() {
        return startTimeBox;
    }

    public ComboBox<String> getEndTimeBox() {
        return endTimeBox;
    }

    // Returns the notes field
    public TextArea getNotesArea() {
        return notesArea;
    }
}
