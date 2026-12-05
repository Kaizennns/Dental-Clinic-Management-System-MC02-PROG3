
package dentalclinic.view.dialog;

import dentalclinic.model.actors.Dentist;
import dentalclinic.view.UiStyle;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class DentistDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;

    // Input controls for the dentist's personal information
    private TextField firstNameField;
    private TextField middleNameField;
    private TextField lastNameField;
    private ComboBox<String> sexBox;
    private DatePicker dateOfBirthPicker;

    // Input controls for the dentist's contact and professional information
    private TextField contactNumberField;
    private TextField emailField;
    private TextField licenseNumberField;
    private TextField specializationField;

    // Creates the dentist dialog and initializes its buttons and form
    public DentistDialog() {
        setTitle("Add Dentist");
        setHeaderText("Enter the dentist's information");

        // Adds Cancel and Save Dentist buttons to the dialog
        saveBtnType = new ButtonType("Save Dentist", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    // Creates and arranges the input controls used to add or edit a dentist
    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        // Creates the text fields for the dentist's name
        firstNameField = new TextField();
        middleNameField = new TextField();
        lastNameField = new TextField();

        // Provides the available sex options and sets Male as the default
        sexBox = new ComboBox<>();
        sexBox.getItems().addAll("Male", "Female");
        sexBox.setValue("Male");
        sexBox.setMaxWidth(Double.MAX_VALUE);

        // Allows the user to select the dentist's date of birth
        dateOfBirthPicker = new DatePicker();
        dateOfBirthPicker.setMaxWidth(Double.MAX_VALUE);

        // Accepts the dentist's contact number
        contactNumberField = new TextField();
        contactNumberField.setPromptText("0917-555-0199");

        // Accepts the dentist's email address
        emailField = new TextField();
        emailField.setPromptText("name@email.com");

        // Accepts the dentist's professional license number
        licenseNumberField = new TextField();
        licenseNumberField.setPromptText("License number");

        // Accepts the dentist's area of specialization
        specializationField = new TextField();
        specializationField.setPromptText("e.g. Orthodontics");

        // Adds each input control to the form with its corresponding label.
        UiStyle.addRow(grid, 0, "First Name *:", firstNameField);
        UiStyle.addRow(grid, 1, "Middle Name:", middleNameField);
        UiStyle.addRow(grid, 2, "Last Name *:", lastNameField);
        UiStyle.addRow(grid, 3, "Sex:", sexBox);
        UiStyle.addRow(grid, 4, "Date of Birth:", dateOfBirthPicker);
        UiStyle.addRow(grid, 5, "Contact Number:", contactNumberField);
        UiStyle.addRow(grid, 6, "Email:", emailField);
        UiStyle.addRow(grid, 7, "License Number *:", licenseNumberField);
        UiStyle.addRow(grid, 8, "Specialization:", specializationField);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Puts the dentist's current information in the form so it can be edited
    public void populateFields(Dentist dentist) {
        setTitle("Edit Dentist");
        setHeaderText("Update the dentist's information");

        // Fills the name fields using the dentist's existing information
        firstNameField.setText(dentist.getFirstName());
        middleNameField.setText(dentist.getMiddleName());
        lastNameField.setText(dentist.getLastName());

        // Sets the selected sex only if the dentist has a recorded value
        if (dentist.getSex() != null) {
            sexBox.setValue(dentist.getSex());
        }

        // Fills the remaining fields using the dentist's existing information
        dateOfBirthPicker.setValue(dentist.getDateOfBirth());
        contactNumberField.setText(dentist.getContactNumber());
        emailField.setText(dentist.getEmail());
        licenseNumberField.setText(dentist.getLicenseNumber());
        specializationField.setText(dentist.getSpecialization());
    }

    // --- GETTERS ---

    // Returns the Save button type so the controller can identify when it is clicked.
    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    // Returns the controls used to retrieve the dentist's personal information.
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

    // Returns the controls used to retrieve the dentist's contact and professional information.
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
