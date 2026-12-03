package dentalclinic.view.dialog;

import dentalclinic.model.actors.Dentist;
import dentalclinic.view.UiStyle;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

// The form for adding a dentist. It is also used for editing one (see fillFrom).
public class DentistDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private TextField firstNameField;
    private TextField middleNameField;
    private TextField lastNameField;
    private ComboBox<String> sexBox;
    private DatePicker dobPicker;
    private TextField contactNumberField;
    private TextField emailField;
    private TextField licenseNumberField;
    private TextField specializationField;

    public DentistDialog() {
        setTitle("Add Dentist");
        setHeaderText("Enter the dentist's information");

        saveBtnType = new ButtonType("Save Dentist", ButtonBar.ButtonData.OK_DONE);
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

        licenseNumberField = new TextField();
        licenseNumberField.setPromptText("License number");

        specializationField = new TextField();
        specializationField.setPromptText("e.g. Orthodontics");

        UiStyle.addRow(grid, 0, "First Name *:", firstNameField);
        UiStyle.addRow(grid, 1, "Middle Name:", middleNameField);
        UiStyle.addRow(grid, 2, "Last Name *:", lastNameField);
        UiStyle.addRow(grid, 3, "Sex:", sexBox);
        UiStyle.addRow(grid, 4, "Date of Birth:", dobPicker);
        UiStyle.addRow(grid, 5, "Contact Number:", contactNumberField);
        UiStyle.addRow(grid, 6, "Email:", emailField);
        UiStyle.addRow(grid, 7, "License Number *:", licenseNumberField);
        UiStyle.addRow(grid, 8, "Specialization:", specializationField);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Puts the dentist's current information in the form so it can be edited
    public void fillFrom(Dentist dentist) {
        setTitle("Edit Dentist");
        setHeaderText("Update the dentist's information");

        firstNameField.setText(dentist.getFirstName());
        middleNameField.setText(dentist.getMiddleName());
        lastNameField.setText(dentist.getLastName());

        if (dentist.getSex() != null) {
            sexBox.setValue(dentist.getSex());
        }

        dobPicker.setValue(dentist.getDateOfBirth());
        contactNumberField.setText(dentist.getContactNumber());
        emailField.setText(dentist.getEmail());
        licenseNumberField.setText(dentist.getLicenseNumber());
        specializationField.setText(dentist.getSpecialization());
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

    public TextField getLicenseNumberField() {
        return licenseNumberField;
    }

    public TextField getSpecializationField() {
        return specializationField;
    }
}