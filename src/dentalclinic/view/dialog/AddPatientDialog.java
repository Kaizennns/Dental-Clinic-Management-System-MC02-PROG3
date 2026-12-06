package dentalclinic.view.dialog;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.history.MedicalHistory;
import dentalclinic.view.UiStyle;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AddPatientDialog extends Dialog<ButtonType> {

    // Stores the button type used to identify when the user clicks the Register button
    private ButtonType registerBtnType;

    // UI components used to collect the patient's personal information
    private TextField firstNameField;
    private TextField middleNameField;
    private TextField lastNameField;
    private ComboBox<String> sexBox;
    private DatePicker dateOfBirthPicker;
    private ComboBox<String> bloodTypeBox;
    private TextField contactNumberField;
    private TextField emailField;
    private TextField occupationField;

    // UI components used to collect the patient's address and contact information
    private TextField streetAddressField;
    private TextField cityField;
    private TextField provinceZipField;
    private TextField guardianNameField;
    private TextField emergencyContactField;
    private TextField emergencyPhoneField;

    // Checkboxes used to collect additional medical information
    private CheckBox isPregnantCheck;
    private CheckBox isTakingBirthControlCheck;
    private CheckBox isNursingCheck;

    // UI components used to collect the patient's lifestyle and family medical history
    private ComboBox<String> smokingStatusBox;
    private ComboBox<String> alcoholUseBox;
    private TextField familyHistoryNotesField;

    // Constructor for creating a new Patient registration dialog
    public AddPatientDialog() {
        setTitle("Register New Patient"); // Sets the title displayed on the dialog window
        setHeaderText("Patient Information & Medical History"); // Sets the heading displayed inside the dialog

        // Creates a custom Register Patient button with an OK_DONE button role
        registerBtnType = new ButtonType("Register Patient", ButtonBar.ButtonData.OK_DONE);

        // Adds the Cancel and Register buttons to the dialog
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, registerBtnType);

        buildForm(); // Creates and arranges the input fields inside the dialog
    }

    // Overloaded constructor for editing an existing Patient
    public AddPatientDialog(Patient patient) {
        setTitle("Edit Patient"); // Sets the title displayed on the dialog window
        setHeaderText("Update Patient Information & Medical History"); // Sets the heading displayed inside the dialog

        // Creates a custom Save Changes button with an OK_DONE button role
        // The controller still identifies it using getRegisterBtnType()
        registerBtnType = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);

        // Adds the Cancel and Save Changes buttons to the dialog
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, registerBtnType);

        buildForm(); // Creates and arranges the input fields inside the dialog

        populateFields(patient); // Fills the input fields with the existing patient information
    }

    // Populates the input fields with the information of an existing Patient
    private void populateFields(Patient patient) {
        // Stops the method if no Patient was provided
        if (patient == null) {
            return;
        }

        // Displays the patient's name
        firstNameField.setText(patient.getFirstName());
        middleNameField.setText(patient.getMiddleName());
        lastNameField.setText(patient.getLastName());

        // Displays the recorded sex, date of birth and blood type
        // A missing sex or blood type stays empty so saving does not replace it with the default choice
        sexBox.setValue(patient.getSex());
        dateOfBirthPicker.setValue(patient.getDateOfBirth());
        bloodTypeBox.setValue(patient.getBloodType().isEmpty() ? null : patient.getBloodType());

        // Displays the contact information and occupation
        contactNumberField.setText(patient.getContactNumber());
        emailField.setText(patient.getEmail());
        occupationField.setText(patient.getOccupation());

        // Displays the address, the province and ZIP code are shown together in one field
        streetAddressField.setText(patient.getAddress());
        cityField.setText(patient.getCity());
        provinceZipField.setText((patient.getProvince() + " " + patient.getZipCode()).trim());

        // Displays the emergency contact (the guardian name is not saved for a patient, so it stays empty)
        emergencyContactField.setText(patient.getEmergencyContactName());
        emergencyPhoneField.setText(patient.getEmergencyContactNumber());

        // Displays the patient's medical history
        MedicalHistory history = patient.getMedicalHistory();

        isPregnantCheck.setSelected(history.getIsPregnant());
        isTakingBirthControlCheck.setSelected(history.getIsTakingBirthControl());
        isNursingCheck.setSelected(history.getIsNursing());

        // The database only keeps Yes or No for smoking and alcohol use,
        // so a patient who smokes or drinks is shown with the first matching choice
        smokingStatusBox.setValue(history.getSmokingStatus() ? "Regular Smoker" : "Never Smoker");
        alcoholUseBox.setValue(history.getAlcoholUse() ? "Occasional / Social" : "None");

        familyHistoryNotesField.setText(history.getFamilyMedicalHistory());
    }

    // Creates and arranges the input fields used for registering a new Patient
    private void buildForm() {

        // Creates a VBox to arrange the form components vertically
        VBox container = new VBox(12);
        container.setPadding(new Insets(16, 20, 14, 20));
        container.setStyle("-fx-background-color: #F6F4EF;");
        container.setPrefWidth(700);

        // Defines the styling applied to TextField components
        String textFieldStyle =
                "-fx-background-color: white;" +
                        "-fx-border-color: #D7E6E4;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 7 10;" +
                        "-fx-font-size: 13px;";

        // Defines the styling applied to ComboBox components
        String comboStyle =
                "-fx-background-color: white;" +
                        "-fx-border-color: #D7E6E4;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 3 8;" +
                        "-fx-font-size: 13px;";

        // Creates the input fields for the patient's first, middle, and last names
        firstNameField = createStyledTextField("Carlo", textFieldStyle);
        middleNameField = createStyledTextField("D.", textFieldStyle);
        lastNameField = createStyledTextField("Mendoza", textFieldStyle);

        // Places the name fields horizontally inside an HBox
        HBox row1 = new HBox(10,
                createFieldGroup("First Name *", firstNameField),
                createFieldGroup("Middle Name", middleNameField),
                createFieldGroup("Last Name *", lastNameField)
        );

        // Creates the sex selection ComboBox
        sexBox = new ComboBox<>();
        sexBox.getItems().addAll("Male", "Female");
        sexBox.setValue("Male"); // Sets Male as the default selection
        sexBox.setMaxWidth(Double.MAX_VALUE);
        sexBox.setStyle(comboStyle);

        // Creates the DatePicker for selecting the patient's date of birth
        dateOfBirthPicker = new DatePicker();
        dateOfBirthPicker.setPromptText("15/05/1996"); // Displays an example date format
        dateOfBirthPicker.setMaxWidth(Double.MAX_VALUE);
        dateOfBirthPicker.setStyle(comboStyle);

        // Creates the blood type selection ComboBox
        bloodTypeBox = new ComboBox<>();
        bloodTypeBox.getItems().addAll("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"); // Adds the available blood types
        bloodTypeBox.setValue("O+"); // Sets O+ as the default selection
        bloodTypeBox.setMaxWidth(Double.MAX_VALUE);
        bloodTypeBox.setStyle(comboStyle);

        // Places the sex, date of birth, and blood type fields horizontally inside an HBox
        HBox row2 = new HBox(10,
                createFieldGroup("Sex", sexBox),
                createFieldGroup("Date of Birth *", dateOfBirthPicker),
                createFieldGroup("Blood Type", bloodTypeBox)
        );

        // Creates the input fields for the patient's contact number, email, and occupation
        contactNumberField = createStyledTextField("0917-555-0199", textFieldStyle);
        emailField = createStyledTextField("carlo@email.com", textFieldStyle);
        occupationField = createStyledTextField("Teacher", textFieldStyle);

        // Places the contact information and occupation fields horizontally inside an HBox
        HBox row3 = new HBox(10,
                createFieldGroup("Contact Number *", contactNumberField),
                createFieldGroup("Email", emailField),
                createFieldGroup("Occupation", occupationField)
        );

        // Creates the input fields for the patient's street address, city, and province or ZIP code
        streetAddressField = createStyledTextField("12 Mabini St", textFieldStyle);
        cityField = createStyledTextField("Cabuyao City", textFieldStyle);
        provinceZipField = createStyledTextField("Laguna 4025", textFieldStyle);

        // Groups each address field with its corresponding label
        VBox streetGroup = createFieldGroup("Street Address", streetAddressField);
        VBox cityGroup = createFieldGroup("City", cityField);
        VBox provZipGroup = createFieldGroup("Province / Zip", provinceZipField);

        // Sets the preferred widths of the address field groups
        streetGroup.setPrefWidth(300);
        cityGroup.setPrefWidth(185);
        provZipGroup.setPrefWidth(185);

        // Places the address field groups horizontally inside an HBox
        HBox row4 = new HBox(10, streetGroup, cityGroup, provZipGroup);

        // Creates the input fields for the patient's guardian and emergency contact information
        guardianNameField = createStyledTextField("N/A", textFieldStyle);
        emergencyContactField = createStyledTextField("Maria Mendoza", textFieldStyle);
        emergencyPhoneField = createStyledTextField("0917-555-0188", textFieldStyle);

        // Places the guardian and emergency contact fields horizontally inside an HBox
        HBox row5 = new HBox(10,
                createFieldGroup("Guardian Name", guardianNameField),
                createFieldGroup("Emergency Contact", emergencyContactField),
                createFieldGroup("Emergency Phone", emergencyPhoneField)
        );

        // Creates checkboxes for additional medical information
        isPregnantCheck = new CheckBox("Pregnant");
        isTakingBirthControlCheck = new CheckBox("Taking Birth Control");
        isNursingCheck = new CheckBox("Nursing");


        isPregnantCheck.setFont(Font.font("Arial", 13));
        isTakingBirthControlCheck.setFont(Font.font("Arial", 13));
        isNursingCheck.setFont(Font.font("Arial", 13));

        // Places the medical information checkboxes horizontally inside an HBox
        HBox row6 = new HBox(18, isPregnantCheck, isTakingBirthControlCheck, isNursingCheck);
        row6.setAlignment(Pos.CENTER_LEFT);
        row6.setPadding(new Insets(2, 0, 2, 0));

        // Creates a horizontal separator to visually divide the form sections
        Separator divider = new Separator();

        // Creates the smoking status selection ComboBox
        smokingStatusBox = new ComboBox<>();
        smokingStatusBox.getItems().addAll("Never Smoker", "Former Smoker", "Occasional Smoker", "Regular Smoker"); // Adds the available smoking status options
        smokingStatusBox.setValue("Never Smoker"); // Sets Never Smoker as the default selection
        smokingStatusBox.setMaxWidth(Double.MAX_VALUE);
        smokingStatusBox.setStyle(comboStyle);

        // Creates the alcohol use selection ComboBox
        alcoholUseBox = new ComboBox<>();
        alcoholUseBox.getItems().addAll("None", "Occasional / Social", "Moderate", "Heavy"); // Adds the available alcohol use options
        alcoholUseBox.setValue("None"); // Sets None as the default selection
        alcoholUseBox.setMaxWidth(Double.MAX_VALUE);
        alcoholUseBox.setStyle(comboStyle);

        // Places the smoking status and alcohol use fields horizontally inside an HBox
        HBox row7 = new HBox(10,
                createFieldGroup("Smoking Status", smokingStatusBox),
                createFieldGroup("Alcohol Use", alcoholUseBox)
        );

        // Creates the input field for the patient's family medical history and notes
        familyHistoryNotesField = createStyledTextField("No significant family history", textFieldStyle);

        // Groups the family history field with its corresponding label
        VBox row8 = createFieldGroup("Family Medical History & Notes", familyHistoryNotesField);

        // Adds all form rows and the separator to the main VBox container
        container.getChildren().addAll(row1, row2, row3, row4, row5, row6, divider, row7, row8);

        // Sets the VBox container as the main content of the dialog
        getDialogPane().setContent(container);

        // Retrieves the Cancel button from the dialog and applies the secondary button style
        Button cancelBtn = (Button) getDialogPane().lookupButton(ButtonType.CANCEL);
        if (cancelBtn != null) {
            cancelBtn.setStyle(UiStyle.SECONDARY);
        }

        // Retrieves the Register button from the dialog and applies the primary button style
        Button registerBtn = (Button) getDialogPane().lookupButton(registerBtnType);
        if (registerBtn != null) {
            registerBtn.setStyle(UiStyle.PRIMARY);
        }
    }

    // Creates a VBox containing a label and its corresponding input control
    private VBox createFieldGroup(String labelText, Control control) {

        // Creates a Label using the provided label text
        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 12)); // Sets the label font to bold
        label.setTextFill(Color.web(UiStyle.TEXT)); // Sets the label text color

        // Places the label and input control vertically inside a VBox
        VBox group = new VBox(4, label, control);
        HBox.setHgrow(group, Priority.ALWAYS);

        return group; // Returns the completed field group
    }

    // Creates a TextField with the specified prompt text and styling
    private TextField createStyledTextField(String prompt, String style) {

        TextField textFieldd = new TextField(); // Creates a new TextField
        textFieldd.setPromptText(prompt); // Sets the placeholder text displayed when the field is empty
        textFieldd.setStyle(style);
        textFieldd.setMaxWidth(Double.MAX_VALUE);

        return textFieldd; // Returns the styled TextField
    }

    // Returns the custom Register button type
    public ButtonType getRegisterBtnType() {
        return registerBtnType;
    }

    // Returns the patient's first name input field
    public TextField getFirstNameField() {
        return firstNameField;
    }

    // Returns the patient's middle name input field
    public TextField getMiddleNameField() {
        return middleNameField;
    }

    // Returns the patient's last name input field
    public TextField getLastNameField() {
        return lastNameField;
    }

    // Returns the patient's sex selection ComboBox
    public ComboBox<String> getSexBox() {
        return sexBox;
    }

    // Returns the patient's date of birth DatePicker
    public DatePicker getDateOfBirthPicker() {
        return dateOfBirthPicker;
    }

    // Returns the patient's blood type selection ComboBox
    public ComboBox<String> getBloodTypeBox() {
        return bloodTypeBox;
    }

    // Returns the patient's contact number input field
    public TextField getContactNumberField() {
        return contactNumberField;
    }

    // Returns the patient's email input field
    public TextField getEmailField() {
        return emailField;
    }

    // Returns the patient's occupation input field
    public TextField getOccupationField() {
        return occupationField;
    }

    // Returns the patient's street address input field
    public TextField getStreetAddressField() {
        return streetAddressField;
    }

    // Returns the patient's city input field
    public TextField getCityField() {
        return cityField;
    }

    // Returns the patient's province and ZIP code input field
    public TextField getProvinceZipField() {
        return provinceZipField;
    }

    // Returns the patient's guardian name input field
    public TextField getGuardianNameField() {
        return guardianNameField;
    }

    // Returns the emergency contact name input field
    public TextField getEmergencyContactField() {
        return emergencyContactField;
    }

    // Returns the emergency contact phone number input field
    public TextField getEmergencyPhoneField() {
        return emergencyPhoneField;
    }

    // Returns the checkbox indicating whether the patient is pregnant
    public CheckBox getIsPregnantCheck() {
        return isPregnantCheck;
    }

    // Returns the checkbox indicating whether the patient is taking birth control
    public CheckBox getIsTakingBirthControlCheck() {
        return isTakingBirthControlCheck;
    }

    // Returns the checkbox indicating whether the patient is nursing
    public CheckBox getIsNursingCheck() {
        return isNursingCheck;
    }

    // Returns the patient's smoking status selection ComboBox
    public ComboBox<String> getSmokingStatusBox() {
        return smokingStatusBox;
    }

    // Returns the patient's alcohol use selection ComboBox
    public ComboBox<String> getAlcoholUseBox() {
        return alcoholUseBox;
    }

    // Returns the patient's family medical history and notes input field
    public TextField getFamilyHistoryNotesField() {
        return familyHistoryNotesField;
    }
}