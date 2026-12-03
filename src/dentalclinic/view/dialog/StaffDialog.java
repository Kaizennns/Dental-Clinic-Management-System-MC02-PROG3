package dentalclinic.view.dialog;

import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.view.UiStyle;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

// The form for adding a clinic staff member. It is also used for editing one (see fillFrom).
public class StaffDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private TextField firstNameField;
    private TextField middleNameField;
    private TextField lastNameField;
    private ComboBox<String> sexBox;
    private DatePicker dobPicker;
    private TextField contactNumberField;
    private TextField emailField;
    private TextField roleField;
    private DatePicker hireDatePicker;

    public StaffDialog() {
        setTitle("Add Clinic Staff");
        setHeaderText("Enter the staff member's information");

        saveBtnType = new ButtonType("Save Staff", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        firstNameField = new TextField();
        middleNameField = new TextField();
        lastNameField = new TextField();

        sexBox = new ComboBox<>();
        sexBox.getItems().addAll("Male", "Female");
        sexBox.setValue("Male");
        sexBox.setMaxWidth(Double.MAX_VALUE);

        dobPicker = new DatePicker();
        dobPicker.setMaxWidth(Double.MAX_VALUE);

        contactNumberField = new TextField();
        contactNumberField.setPromptText("0917-555-0199");

        emailField = new TextField();
        emailField.setPromptText("name@email.com");

        roleField = new TextField();
        roleField.setPromptText("e.g. Receptionist, Dental Assistant");

        hireDatePicker = new DatePicker();
        hireDatePicker.setMaxWidth(Double.MAX_VALUE);

        UiStyle.addRow(grid, 0, "First Name *:", firstNameField);
        UiStyle.addRow(grid, 1, "Middle Name:", middleNameField);
        UiStyle.addRow(grid, 2, "Last Name *:", lastNameField);
        UiStyle.addRow(grid, 3, "Sex:", sexBox);
        UiStyle.addRow(grid, 4, "Date of Birth:", dobPicker);
        UiStyle.addRow(grid, 5, "Contact Number:", contactNumberField);
        UiStyle.addRow(grid, 6, "Email:", emailField);
        UiStyle.addRow(grid, 7, "Role *:", roleField);
        UiStyle.addRow(grid, 8, "Hire Date:", hireDatePicker);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Puts the staff member's current information in the form so it can be edited
    public void fillFrom(ClinicStaff staff) {
        setTitle("Edit Clinic Staff");
        setHeaderText("Update the staff member's information");

        firstNameField.setText(staff.getFirstName());
        middleNameField.setText(staff.getMiddleName());
        lastNameField.setText(staff.getLastName());

        if (staff.getSex() != null) {
            sexBox.setValue(staff.getSex());
        }

        dobPicker.setValue(staff.getDateOfBirth());
        contactNumberField.setText(staff.getContactNumber());
        emailField.setText(staff.getEmail());
        roleField.setText(staff.getRole());
        hireDatePicker.setValue(staff.getHiredate());
    }

    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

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

    public DatePicker getDobPicker() {
        return dobPicker;
    }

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