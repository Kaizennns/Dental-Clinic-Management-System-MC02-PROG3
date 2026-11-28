package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class RescheduleDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private TextField patientField;
    private TextField reasonField;
    private ComboBox<String> dentistBox;
    private ComboBox<String> staffBox;
    private DatePicker appointmentDatePicker;
    private ComboBox<String> startTimeBox;
    private ComboBox<String> endTimeBox;
    private TextArea notesArea;

    public RescheduleDialog() {
        setTitle("Reschedule Appointment");
        setHeaderText("Reschedule Existing Appointment");

        saveBtnType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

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

        dentistBox = new ComboBox<>();
        dentistBox.setPromptText("Select dentist");
        dentistBox.setMaxWidth(Double.MAX_VALUE);

        staffBox = new ComboBox<>();
        staffBox.setPromptText("Select staff");
        staffBox.setMaxWidth(Double.MAX_VALUE);

        appointmentDatePicker = new DatePicker();
        appointmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Same time format as AppointmentDialog, e.g. "09:00 AM"
        startTimeBox = UiStyle.timeBox("Start time");
        endTimeBox = UiStyle.timeBox("End time");

        notesArea = new TextArea();
        notesArea.setPromptText("Notes");
        notesArea.setPrefRowCount(2);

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

    // True when both times are picked and the end is after the start
    public boolean hasValidTimeRange() {
        return UiStyle.isValidTimeRange(startTimeBox.getValue(), endTimeBox.getValue());
    }

    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }
    public TextField getPatientField() {
        return patientField;
    }
    public TextField getReasonField() {
        return reasonField;
    }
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
    public TextArea getNotesArea() {
        return notesArea;
    }
}