package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AddPatientDialog extends Dialog<ButtonType> {

    private ButtonType registerBtnType;
    private TextField firstNameField;
    private TextField middleNameField;
    private TextField lastNameField;
    private ComboBox<String> sexBox;
    private DatePicker dobPicker;
    private ComboBox<String> bloodTypeBox;
    private TextField contactNumberField;
    private TextField emailField;
    private TextField occupationField;
    private TextField streetAddressField;
    private TextField cityField;
    private TextField provinceZipField;
    private TextField guardianNameField;
    private TextField emergencyContactField;
    private TextField emergencyPhoneField;
    private CheckBox isPregnantCheck;
    private CheckBox isTakingBirthControlCheck;
    private CheckBox isNursingCheck;
    private ComboBox<String> smokingStatusBox;
    private ComboBox<String> alcoholUseBox;
    private TextField familyHistoryNotesField;

    public AddPatientDialog() {
        setTitle("Register New Patient");
        setHeaderText("Patient Information & Medical History");

        registerBtnType = new ButtonType("Register Patient", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, registerBtnType);

        buildForm();
    }

    private void buildForm() {
        VBox container = new VBox(12);
        container.setPadding(new Insets(16, 20, 14, 20));
        container.setStyle("-fx-background-color: #F6F4EF;");
        container.setPrefWidth(700);

        String inputStyle =
                "-fx-background-color: white;" +
                        "-fx-border-color: #D7E6E4;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 7 10;" +
                        "-fx-font-size: 13px;";

        String comboStyle =
                "-fx-background-color: white;" +
                        "-fx-border-color: #D7E6E4;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 3 8;" +
                        "-fx-font-size: 13px;";

        firstNameField = createStyledTextField("Carlo", inputStyle);
        middleNameField = createStyledTextField("D.", inputStyle);
        lastNameField = createStyledTextField("Mendoza", inputStyle);
        HBox row1 = new HBox(10,
                createFieldGroup("First Name *", firstNameField),
                createFieldGroup("Middle Name", middleNameField),
                createFieldGroup("Last Name *", lastNameField)
        );

        sexBox = new ComboBox<>();
        sexBox.getItems().addAll("Male", "Female");
        sexBox.setValue("Male");
        sexBox.setMaxWidth(Double.MAX_VALUE);
        sexBox.setStyle(comboStyle);

        dobPicker = new DatePicker();
        dobPicker.setPromptText("15/05/1996");
        dobPicker.setMaxWidth(Double.MAX_VALUE);
        dobPicker.setStyle(comboStyle);

        bloodTypeBox = new ComboBox<>();
        bloodTypeBox.getItems().addAll("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-");
        bloodTypeBox.setValue("O+");
        bloodTypeBox.setMaxWidth(Double.MAX_VALUE);
        bloodTypeBox.setStyle(comboStyle);

        HBox row2 = new HBox(10,
                createFieldGroup("Sex", sexBox),
                createFieldGroup("Date of Birth *", dobPicker),
                createFieldGroup("Blood Type", bloodTypeBox)
        );

        contactNumberField = createStyledTextField("0917-555-0199", inputStyle);
        emailField = createStyledTextField("carlo@email.com", inputStyle);
        occupationField = createStyledTextField("Teacher", inputStyle);
        HBox row3 = new HBox(10,
                createFieldGroup("Contact Number *", contactNumberField),
                createFieldGroup("Email", emailField),
                createFieldGroup("Occupation", occupationField)
        );

        streetAddressField = createStyledTextField("12 Mabini St", inputStyle);
        cityField = createStyledTextField("Cabuyao City", inputStyle);
        provinceZipField = createStyledTextField("Laguna 4025", inputStyle);

        VBox streetGroup = createFieldGroup("Street Address", streetAddressField);
        VBox cityGroup = createFieldGroup("City", cityField);
        VBox provZipGroup = createFieldGroup("Province / Zip", provinceZipField);
        streetGroup.setPrefWidth(300);
        cityGroup.setPrefWidth(185);
        provZipGroup.setPrefWidth(185);
        HBox row4 = new HBox(10, streetGroup, cityGroup, provZipGroup);

        guardianNameField = createStyledTextField("N/A", inputStyle);
        emergencyContactField = createStyledTextField("Maria Mendoza", inputStyle);
        emergencyPhoneField = createStyledTextField("0917-555-0188", inputStyle);
        HBox row5 = new HBox(10,
                createFieldGroup("Guardian Name", guardianNameField),
                createFieldGroup("Emergency Contact", emergencyContactField),
                createFieldGroup("Emergency Phone", emergencyPhoneField)
        );

        isPregnantCheck = new CheckBox("Pregnant");
        isTakingBirthControlCheck = new CheckBox("Taking Birth Control");
        isNursingCheck = new CheckBox("Nursing");
        isPregnantCheck.setFont(Font.font("Arial", 13));
        isTakingBirthControlCheck.setFont(Font.font("Arial", 13));
        isNursingCheck.setFont(Font.font("Arial", 13));

        HBox row6 = new HBox(18, isPregnantCheck, isTakingBirthControlCheck, isNursingCheck);
        row6.setAlignment(Pos.CENTER_LEFT);
        row6.setPadding(new Insets(2, 0, 2, 0));

        Separator divider = new Separator();

        smokingStatusBox = new ComboBox<>();
        smokingStatusBox.getItems().addAll("Never Smoker", "Former Smoker", "Occasional Smoker", "Regular Smoker");
        smokingStatusBox.setValue("Never Smoker");
        smokingStatusBox.setMaxWidth(Double.MAX_VALUE);
        smokingStatusBox.setStyle(comboStyle);

        alcoholUseBox = new ComboBox<>();
        alcoholUseBox.getItems().addAll("None", "Occasional / Social", "Moderate", "Heavy");
        alcoholUseBox.setValue("None");
        alcoholUseBox.setMaxWidth(Double.MAX_VALUE);
        alcoholUseBox.setStyle(comboStyle);

        HBox row7 = new HBox(10,
                createFieldGroup("Smoking Status", smokingStatusBox),
                createFieldGroup("Alcohol Use", alcoholUseBox)
        );

        familyHistoryNotesField = createStyledTextField("No significant family history", inputStyle);
        VBox row8 = createFieldGroup("Family Medical History & Notes", familyHistoryNotesField);

        container.getChildren().addAll(row1, row2, row3, row4, row5, row6, divider, row7, row8);
        getDialogPane().setContent(container);

        Button cancelBtn = (Button) getDialogPane().lookupButton(ButtonType.CANCEL);
        if (cancelBtn != null) {
            cancelBtn.setStyle(UiStyle.SECONDARY);
        }
        Button registerBtn = (Button) getDialogPane().lookupButton(registerBtnType);
        if (registerBtn != null) {
            registerBtn.setStyle(UiStyle.PRIMARY);
        }
    }

    private VBox createFieldGroup(String labelText, Control control) {
        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        label.setTextFill(Color.web(UiStyle.TEXT));

        VBox group = new VBox(4, label, control);
        HBox.setHgrow(group, Priority.ALWAYS);
        return group;
    }

    private TextField createStyledTextField(String prompt, String style) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(style);
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    public ButtonType getRegisterBtnType() {
        return registerBtnType;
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
    public ComboBox<String> getBloodTypeBox() {
        return bloodTypeBox;
    }
    public TextField getContactNumberField() {
        return contactNumberField;
    }
    public TextField getEmailField() {
        return emailField;
    }
    public TextField getOccupationField() {
        return occupationField;
    }
    public TextField getStreetAddressField() {
        return streetAddressField;
    }
    public TextField getCityField() {
        return cityField;
    }
    public TextField getProvinceZipField() {
        return provinceZipField;
    }
    public TextField getGuardianNameField() {
        return guardianNameField;
    }
    public TextField getEmergencyContactField() {
        return emergencyContactField;
    }
    public TextField getEmergencyPhoneField() {
        return emergencyPhoneField;
    }
    public CheckBox getIsPregnantCheck() {
        return isPregnantCheck;
    }
    public CheckBox getIsTakingBirthControlCheck() {
        return isTakingBirthControlCheck;
    }
    public CheckBox getIsNursingCheck() {
        return isNursingCheck;
    }
    public ComboBox<String> getSmokingStatusBox() {
        return smokingStatusBox;
    }
    public ComboBox<String> getAlcoholUseBox() {
        return alcoholUseBox;
    }
    public TextField getFamilyHistoryNotesField() {
        return familyHistoryNotesField;
    }
}