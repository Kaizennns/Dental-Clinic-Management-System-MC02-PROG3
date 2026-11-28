package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class RescheduleDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private TextField patientField;
    private TextField reasonField;
    private ComboBox<String> dentistBox;
    private ComboBox<String> staffBox;
    private DatePicker appointmentDatePicker;
    private TextField startTimeField;
    private TextField endTimeField;
    private TextArea notesArea;

    public RescheduleDialog() {
        setTitle("Reschedule Appointment");
        setHeaderText("Reschedule Existing Appointment");

        saveBtnType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.setStyle("-fx-background-color: #F6F4EF;");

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

        startTimeField = new TextField();
        startTimeField.setPromptText("e.g. 09:00");

        endTimeField = new TextField();
        endTimeField.setPromptText("e.g. 10:00");

        notesArea = new TextArea();
        notesArea.setPromptText("Notes");
        notesArea.setPrefRowCount(2);

        grid.add(new Label("Patient:"), 0, 0);        grid.add(patientField, 1, 0);
        grid.add(new Label("Reason:"), 0, 1);         grid.add(reasonField, 1, 1);
        grid.add(new Label("Dentist *:"), 0, 2);      grid.add(dentistBox, 1, 2);
        grid.add(new Label("Staff:"), 0, 3);          grid.add(staffBox, 1, 3);
        grid.add(new Label("Date *:"), 0, 4);         grid.add(appointmentDatePicker, 1, 4);
        grid.add(new Label("Start time *:"), 0, 5);   grid.add(startTimeField, 1, 5);
        grid.add(new Label("End time *:"), 0, 6);     grid.add(endTimeField, 1, 6);
        grid.add(new Label("Notes:"), 0, 7);          grid.add(notesArea, 1, 7);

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

    public ButtonType getSaveBtnType() { return saveBtnType; }
    public TextField getPatientField() { return patientField; }
    public TextField getReasonField() { return reasonField; }
    public ComboBox<String> getDentistBox() { return dentistBox; }
    public ComboBox<String> getStaffBox() { return staffBox; }
    public DatePicker getAppointmentDatePicker() { return appointmentDatePicker; }
    public TextField getStartTimeField() { return startTimeField; }
    public TextField getEndTimeField() { return endTimeField; }
    public TextArea getNotesArea() { return notesArea; }
}