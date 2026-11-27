package dentalclinic.view.dialog;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class AppointmentDialog extends Dialog<ButtonType> {

    private ComboBox<String> patientBox;
    private ComboBox<String> dentistBox;
    private ComboBox<String> staffBox;
    private DatePicker appointmentDatePicker;
    private TextField startTimeField;
    private TextField endTimeField;
    private TextField reasonForVisitField;
    private ComboBox<String> appointmentStatusBox;
    private TextArea notesArea;

    public AppointmentDialog() {
        setTitle("Schedule Appointment");
        setHeaderText("Create an Appointment linking Patient, Dentist, and ClinicStaff");

        ButtonType saveBtnType = new ButtonType("Save Appointment", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select Patient (patientID)");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        dentistBox = new ComboBox<>();
        dentistBox.setPromptText("Select Dentist (dentistID)");
        dentistBox.setMaxWidth(Double.MAX_VALUE);

        staffBox = new ComboBox<>();
        staffBox.setPromptText("Select Clinic Staff (staff_ID)");
        staffBox.setMaxWidth(Double.MAX_VALUE);

        appointmentDatePicker = new DatePicker();
        startTimeField = new TextField();
        startTimeField.setPromptText("e.g. 09:00 AM");
        endTimeField = new TextField();
        endTimeField.setPromptText("e.g. 10:00 AM");

        reasonForVisitField = new TextField();
        reasonForVisitField.setPromptText("Reason for visit");

        appointmentStatusBox = new ComboBox<>();
        appointmentStatusBox.getItems().addAll("Pending", "Confirmed", "In Progress", "Completed", "Cancelled", "No-Show");
        appointmentStatusBox.setValue("Pending");
        appointmentStatusBox.setMaxWidth(Double.MAX_VALUE);

        notesArea = new TextArea();
        notesArea.setPromptText("Appointment notes...");
        notesArea.setPrefRowCount(2);

        grid.add(new Label("Patient *:"), 0, 0);          grid.add(patientBox, 1, 0);
        grid.add(new Label("Dentist *:"), 0, 1);          grid.add(dentistBox, 1, 1);
        grid.add(new Label("Clinic Staff:"), 0, 2);       grid.add(staffBox, 1, 2);
        grid.add(new Label("Appointment Date *:"), 0, 3); grid.add(appointmentDatePicker, 1, 3);
        grid.add(new Label("Start Time *:"), 0, 4);       grid.add(startTimeField, 1, 4);
        grid.add(new Label("End Time *:"), 0, 5);         grid.add(endTimeField, 1, 5);
        grid.add(new Label("Reason for Visit *:"), 0, 6); grid.add(reasonForVisitField, 1, 6);
        grid.add(new Label("Status *:"), 0, 7);           grid.add(appointmentStatusBox, 1, 7);
        grid.add(new Label("Notes:"), 0, 8);              grid.add(notesArea, 1, 8);

        getDialogPane().setContent(grid);
    }

    public ComboBox<String> getPatientBox() { return patientBox; }
    public ComboBox<String> getDentistBox() { return dentistBox; }
    public ComboBox<String> getStaffBox() { return staffBox; }
    public DatePicker getAppointmentDatePicker() { return appointmentDatePicker; }
    public TextField getStartTimeField() { return startTimeField; }
    public TextField getEndTimeField() { return endTimeField; }
    public TextField getReasonForVisitField() { return reasonForVisitField; }
    public ComboBox<String> getAppointmentStatusBox() { return appointmentStatusBox; }
    public TextArea getNotesArea() { return notesArea; }
}