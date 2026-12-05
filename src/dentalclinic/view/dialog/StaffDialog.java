
package dentalclinic.view.dialog;

import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.view.UiStyle;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class StaffDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;

    // Input controls for the staff member's personal information
    private TextField firstNameField;
    private TextField middleNameField;
    private TextField lastNameField;
    private ComboBox<String> sexBox;
    private DatePicker dateOfBirthPicker;

    // Input controls for the staff member's contact and employment information.
    private TextField contactNumberField;
    private TextField emailField;
    private TextField roleField;
    private DatePicker hireDatePicker;

    // Creates the staff dialog and initializes its buttons and form
    public StaffDialog() {
        setTitle("Add Clinic Staff");
        setHeaderText("Enter the staff member's information");

        // Adds Cancel and Save Staff buttons to the dialog
        saveBtnType = new ButtonType("Save Staff", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    // Creates and arranges the input controls used to add or edit a staff member
    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        // Creates the text fields for the staff member's name
        firstNameField = new TextField();
        middleNameField = new TextField();
        lastNameField = new TextField();

        // Provides the available sex options and sets Male as the default
        sexBox = new ComboBox<>();
        sexBox.getItems().addAll("Male", "Female");
        sexBox.setValue("Male"); // default
        sexBox.setMaxWidth(Double.MAX_VALUE);

        // Allows the user to select the staff member's date of birth
        dateOfBirthPicker = new DatePicker();
        dateOfBirthPicker.setMaxWidth(Double.MAX_VALUE);

        // Accepts the staff member's contact number
        contactNumberField = new TextField();
        contactNumberField.setPromptText("0917-555-0199");

        // Accepts the staff member's email address
        emailField = new TextField();
        emailField.setPromptText("name@email.com");

        // Accepts the staff member's job role in the clinic
        roleField = new TextField();
        roleField.setPromptText("e.g. Receptionist, Dental Assistant");

        // Allows the user to select the date the staff member was hired
        hireDatePicker = new DatePicker();
        hireDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Adds each input control to the form with its corresponding label
        UiStyle.addRow(grid, 0, "First Name *:", firstNameField);
        UiStyle.addRow(grid, 1, "Middle Name:", middleNameField);
        UiStyle.addRow(grid, 2, "Last Name *:", lastNameField);
        UiStyle.addRow(grid, 3, "Sex:", sexBox);
        UiStyle.addRow(grid, 4, "Date of Birth:", dateOfBirthPicker);
        UiStyle.addRow(grid, 5, "Contact Number:", contactNumberField);
        UiStyle.addRow(grid, 6, "Email:", emailField);
        UiStyle.addRow(grid, 7, "Role *:", roleField);
        UiStyle.addRow(grid, 8, "Hire Date:", hireDatePicker);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Puts the staff member's current information in the form so it can be edited
    public void populateFields(ClinicStaff staff) {
        setTitle("Edit Clinic Staff");
        setHeaderText("Update the staff member's information");

        // Fills the name fields using the existing staff member's information
        firstNameField.setText(staff.getFirstName());
        middleNameField.setText(staff.getMiddleName());
        lastNameField.setText(staff.getLastName());

        // Sets the selected sex only if the staff member has a recorded value
        if (staff.getSex() != null) {
            sexBox.setValue(staff.getSex());
        }

        // Fills the remaining fields using the staff member's existing information
        dateOfBirthPicker.setValue(staff.getDateOfBirth());
        contactNumberField.setText(staff.getContactNumber());
        emailField.setText(staff.getEmail());
        roleField.setText(staff.getRole());
        hireDatePicker.setValue(staff.getHiredate());
    }

    // --- GETTERS ---

    // Returns the Save button type so the controller can identify when it is clicked
    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    // Returns the controls used to retrieve the staff member's personal information
    public TextField getFirstNameField() {
        return firstNameField;
    }

    public TextField getMiddleNameField() {
        return middleNameField;
    }

    public TextField getLastNameField() {
        return lastNameField;
    }

    public ComboBox<String> getSexBox() {
        return sexBox;
    }

    public DatePicker getDateOfBirthPicker() {
        return dateOfBirthPicker;
    }

    // Returns the controls used to retrieve the staff member's contact and employment information
    public TextField getContactNumberField() {
        return contactNumberField;
    }

    public TextField getEmailField() {
        return emailField;
    }

    public TextField getRoleField() {
        return roleField;
    }

    public DatePicker getHireDatePicker() {
        return hireDatePicker;
    }
}
