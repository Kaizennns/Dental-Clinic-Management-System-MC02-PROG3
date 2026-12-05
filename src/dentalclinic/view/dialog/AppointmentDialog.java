
package dentalclinic.view.dialog;

import dentalclinic.model.enums.AppointmentStatus;   // CHANGED (new import)
import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class AppointmentDialog extends Dialog<ButtonType> {

    // Stores the button type used to identify when the user clicks the Save button
    private ButtonType saveBtnType;

    // UI components used to select the patient, dentist, and clinic staff assigned to the appointment
    private ComboBox<String> patientBox;
    private ComboBox<String> dentistBox;
    private ComboBox<String> staffBox;

    // UI components used to select the appointment date and time
    private DatePicker appointmentDatePicker;
    private ComboBox<String> startTimeBox;
    private ComboBox<String> endTimeBox;

    // UI components used to collect the reason for the visit, appointment status, and additional notes
    private TextField reasonForVisitField;
    private ComboBox<String> appointmentStatusBox;
    private TextArea notesArea;

    // Constructor for creating a new Appointment
    public AppointmentDialog() {
        setTitle("Schedule Appointment"); // Sets the title displayed on the dialog window
        setHeaderText("Choose the patient, dentist and time for the visit"); // heading

        // Creates a custom Save Appointment button with an OK_DONE button role
        saveBtnType = new ButtonType("Save Appointment", ButtonBar.ButtonData.OK_DONE);

        // Adds the Cancel and Save buttons to the dialog
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm(); // Creates and arranges the input fields inside the dialog
    }

    // Creates and arranges the input fields used for scheduling a new Appointment
    private void buildForm() {

        // Creates a GridPane layout
        GridPane grid = UiStyle.formGrid();

        // Creates the patient selection ComboBox
        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select patient");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the dentist selection ComboBox
        dentistBox = new ComboBox<>();
        dentistBox.setPromptText("Select dentist");
        dentistBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the clinic staff selection ComboBox
        staffBox = new ComboBox<>();
        staffBox.setPromptText("Select clinic staff");
        staffBox.setMaxWidth(Double.MAX_VALUE);

        // Creates a DatePicker for selecting the appointment date
        appointmentDatePicker = new DatePicker();
        appointmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Creates the start and end time selection ComboBoxes using the predefined time format from UiStyle
        startTimeBox = UiStyle.timeBox("Start time");
        endTimeBox = UiStyle.timeBox("End time");

        // Creates the input field for the reason for the appointment
        reasonForVisitField = new TextField();
        reasonForVisitField.setPromptText("Reason for visit"); // Displays a prompt for the reason for the visit

        // Creates the appointment status dropdown with Scheduled as the first item and default selection
        appointmentStatusBox = UiStyle.filterBox(AppointmentStatus.SCHEDULED.name());

        // Adds the other statuses from the AppointmentStatus enum after it
        // This keeps the dropdown consistent with the defined appointment statuses
        for (AppointmentStatus status : AppointmentStatus.values()) {
            if (status != AppointmentStatus.SCHEDULED) {
                appointmentStatusBox.getItems().add(status.name());
            }
        }

        appointmentStatusBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the input area for additional appointment notes
        notesArea = new TextArea();
        notesArea.setPromptText("Appointment notes...");
        notesArea.setPrefRowCount(2);

        // Adds the labels and their corresponding input fields to the GridPane
        // The first number represents the row, followed by the label and its corresponding input component
        UiStyle.addRow(grid, 0, "Patient *:", patientBox);
        UiStyle.addRow(grid, 1, "Dentist *:", dentistBox);
        UiStyle.addRow(grid, 2, "Clinic Staff:", staffBox);
        UiStyle.addRow(grid, 3, "Appointment Date *:", appointmentDatePicker);
        UiStyle.addRow(grid, 4, "Start Time *:", startTimeBox);
        UiStyle.addRow(grid, 5, "End Time *:", endTimeBox);
        UiStyle.addRow(grid, 6, "Reason for Visit *:", reasonForVisitField);
        UiStyle.addRow(grid, 7, "Status *:", appointmentStatusBox);
        UiStyle.addRow(grid, 8, "Notes:", notesArea);

        // Sets the GridPane as the main content of the dialog
        getDialogPane().setContent(grid);

        // Applies the predefined dialog styling and styles the Save and Cancel buttons
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Checks whether both appointment times are selected and the end time is after the start time
    public boolean hasValidTimeRange() {
        return UiStyle.isValidTimeRange(startTimeBox.getValue(), endTimeBox.getValue());
    }

    // Returns the custom Save button type
    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    // Returns the patient selection ComboBox
    public ComboBox<String> getPatientBox() {
        return patientBox;
    }

    // Returns the dentist selection ComboBox
    public ComboBox<String> getDentistBox() {
        return dentistBox;
    }

    // Returns the clinic staff selection ComboBox
    public ComboBox<String> getStaffBox() {
        return staffBox;
    }

    // Returns the appointment date DatePicker
    public DatePicker getAppointmentDatePicker() {
        return appointmentDatePicker;
    }

    // Returns the appointment start time selection ComboBox
    public ComboBox<String> getStartTimeBox() {
        return startTimeBox;
    }

    // Returns the appointment end time selection ComboBox
    public ComboBox<String> getEndTimeBox() {
        return endTimeBox;
    }

    // Returns the reason for visit input field
    public TextField getReasonForVisitField() {
        return reasonForVisitField;
    }

    // Returns the appointment status selection ComboBox
    public ComboBox<String> getAppointmentStatusBox() {
        return appointmentStatusBox;
    }

    // Returns the appointment notes input area
    public TextArea getNotesArea() {
        return notesArea;
    }
}
