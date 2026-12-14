package dentalclinic.controller;

import dentalclinic.database.PatientDAO;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.history.MedicalHistory;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.PatientsView;
import dentalclinic.view.dialog.AddPatientDialog;
import dentalclinic.view.dialog.PatientClinicalProfileDialog;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class PatientController {
    private final PatientsView view;

    private final PatientDAO patientDAO = new PatientDAO();

    // All patients are kept here, shared with the other controllers
    private final ClinicRepository repository;

    public PatientController(PatientsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;
        view.getAddPatientBtn().setOnAction(event -> handleAddPatient());

        // Refreshes the patients table whenever the user types in the search field
        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> showPatients()
        );

        // Handles patient deletion requests from the table.
        view.setOnDeleteAction(patientName -> handleDeletePatient(patientName));

        // Handles patient edit requests from the table.
        view.setOnEditAction(patientName -> handleEditPatient(patientName));

        // Handles requests to view a patient's clinical profile.
        view.setOnClinicalProfileAction(patientName -> handleClinicalProfile(patientName));

        // Initially loads the patients into the table
        showPatients();
    }

    // Fills the table with the patients that match the search text (name, email or contact number)
    private void showPatients() {
        // Retrieves the keyword entered by the user in the search field
        String keyword = view.getSearchField().getText();
        ArrayList<String> rows = new ArrayList<>();

        // Loops through the patients returned by the repository's search method
        for (Patient patient : repository.searchPatients(keyword)) {
            rows.add(patient.getPersonID()
                    + " | " + patient.getFullName()
                    + " | " + nullToEmpty(patient.getSex())
                    + " | " + patient.getDateOfBirth()
                    + " | " + nullToEmpty(patient.getBloodType())
                    + " | " + nullToEmpty(patient.getContactNumber())
                    + " | " + nullToEmpty(patient.getEmail())
                    + " | " + nullToEmpty(patient.getCity()));
        }

        view.getPatientsTable().getItems().setAll(rows);
    }


    private void handleAddPatient() {
        AddPatientDialog dialog = new AddPatientDialog();

        dialog.showAndWait().ifPresent(response -> {
            if (response == dialog.getRegisterBtnType()) {

                // Retrieve patient information
                String firstName = dialog.getFirstNameField().getText();
                String middleName = dialog.getMiddleNameField().getText();
                String lastName = dialog.getLastNameField().getText();

                String sex = dialog.getSexBox().getValue();
                LocalDate dateOfBirth = dialog.getDateOfBirthPicker().getValue();
                String bloodType = dialog.getBloodTypeBox().getValue();

                String contactNumber = dialog.getContactNumberField().getText();
                String email = dialog.getEmailField().getText();
                String occupation = dialog.getOccupationField().getText();

                String streetAddress = dialog.getStreetAddressField().getText();
                String city = dialog.getCityField().getText();

                // Separate province and ZIP code
                String provinceZip = dialog.getProvinceZipField().getText().trim();
                String province = provinceZip;
                String zipCode = "";

                String[] parts = provinceZip.split("\\s+");

                if (parts.length > 1 && parts[parts.length - 1].matches("\\d{4}")) {
                    zipCode = parts[parts.length - 1];
                    province = provinceZip.substring(
                            0, provinceZip.lastIndexOf(zipCode)
                    ).trim();
                }

                String emergencyContact = dialog.getEmergencyContactField().getText();
                String emergencyPhone = dialog.getEmergencyPhoneField().getText();

                boolean isPregnant = dialog.getIsPregnantCheck().isSelected();
                boolean isTakingBirthControl =
                        dialog.getIsTakingBirthControlCheck().isSelected();
                boolean isNursing = dialog.getIsNursingCheck().isSelected();

                String smokingStatus = dialog.getSmokingStatusBox().getValue();
                String alcoholUse = dialog.getAlcoholUseBox().getValue();
                String familyHistoryNotes =
                        dialog.getFamilyHistoryNotesField().getText();

                // Convert selections into boolean values
                boolean isSmoking =
                        smokingStatus != null && !smokingStatus.equals("Never Smoker");

                boolean isDrinkingAlcohol =
                        alcoholUse != null && !alcoholUse.equals("None");

                try {
                    // Create Patient with Medical History information
                    Patient patient = new Patient(
                            0,
                            firstName,
                            middleName,
                            lastName,
                            contactNumber,
                            email,
                            dateOfBirth,
                            sex,
                            streetAddress,
                            city,
                            province,
                            zipCode,
                            occupation,
                            bloodType,
                            emergencyContact,
                            emergencyPhone,
                            0,
                            familyHistoryNotes,
                            isSmoking,
                            isDrinkingAlcohol,
                            isPregnant,
                            isNursing,
                            isTakingBirthControl,
                            "",
                            0.0
                    );

                    // Save patient, medical history, and teeth
                    patientDAO.insertWithHistory(patient);

                    // Refresh the repository from the database (the new patient has its ID now)
                    loadPatients();

                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Registration Successful");
                    alert.setHeaderText("Patient Registered");
                    alert.setContentText(
                            firstName + " " + lastName + " has been registered successfully."
                    );
                    alert.showAndWait();

                } catch (SQLException | IllegalArgumentException e) {
                    e.printStackTrace();
                    showError("Unable to register patient. Please check the information and try again.");
                }
            }
        });
    }


    // Opens the Edit Patient dialog for the selected row and saves the changes to MySQL and the repository.
    private void handleEditPatient(String patientName) {
        Patient selected = findPatientByName(patientName);

        if (selected == null) {
            showError("The selected patient could not be found.");
            return;
        }

        // The dialog starts with the patient's current information
        AddPatientDialog dialog = new AddPatientDialog(selected);

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getRegisterBtnType()) {
                return;
            }

            // Convert selections into boolean values (same as when registering a patient)
            String smokingStatus = dialog.getSmokingStatusBox().getValue();
            String alcoholUse = dialog.getAlcoholUseBox().getValue();

            boolean isSmoking =
                    smokingStatus != null && !smokingStatus.equals("Never Smoker");

            boolean isDrinkingAlcohol =
                    alcoholUse != null && !alcoholUse.equals("None");

            // Separate province and ZIP code
            String[] provinceAndZip = splitProvinceAndZip(dialog.getProvinceZipField().getText());

            MedicalHistory history = selected.getMedicalHistory();

            try {
                // Build the changed patient first. The Patient class checks every value
                // The ID, medical history ID, additional notes and discount rate stay the same
                Patient updated = new Patient(
                        selected.getPersonID(),
                        dialog.getFirstNameField().getText(),
                        dialog.getMiddleNameField().getText(),
                        dialog.getLastNameField().getText(),
                        dialog.getContactNumberField().getText(),
                        dialog.getEmailField().getText(),
                        dialog.getDateOfBirthPicker().getValue(),
                        dialog.getSexBox().getValue(),
                        dialog.getStreetAddressField().getText(),
                        dialog.getCityField().getText(),
                        provinceAndZip[0],
                        provinceAndZip[1],
                        dialog.getOccupationField().getText(),
                        dialog.getBloodTypeBox().getValue(),
                        dialog.getEmergencyContactField().getText(),
                        dialog.getEmergencyPhoneField().getText(),
                        history.getMedicalHistoryID(),
                        dialog.getFamilyHistoryNotesField().getText(),
                        isSmoking,
                        isDrinkingAlcohol,
                        dialog.getIsPregnantCheck().isSelected(),
                        dialog.getIsNursingCheck().isSelected(),
                        dialog.getIsTakingBirthControlCheck().isSelected(),
                        history.getAdditionalNotes(),
                        selected.getDiscountRate()
                );

                // Updates the patient and the medical history in MySQL
                if (patientDAO.update(updated)) {

                    // Saved in MySQL, so change the patient in the repository too
                    // The same object is kept because appointments, records and invoices point to it
                    selected.setFirstName(updated.getFirstName());
                    selected.setMiddleName(updated.getMiddleName());
                    selected.setLastName(updated.getLastName());
                    selected.setContactNumber(updated.getContactNumber());
                    selected.setEmail(updated.getEmail());
                    selected.setDateOfBirth(updated.getDateOfBirth());
                    selected.setSex(updated.getSex());
                    selected.setAddress(updated.getAddress());
                    selected.setCity(updated.getCity());
                    selected.setProvince(updated.getProvince());
                    selected.setZipCode(updated.getZipCode());
                    selected.setOccupation(updated.getOccupation());
                    selected.setBloodType(updated.getBloodType());
                    selected.setEmergencyContactName(updated.getEmergencyContactName());
                    selected.setEmergencyContactNumber(updated.getEmergencyContactNumber());

                    history.setFamilyMedicalHistory(updated.getMedicalHistory().getFamilyMedicalHistory());
                    history.setSmokingStatus(isSmoking);
                    history.setAlcoholUse(isDrinkingAlcohol);
                    history.setPregnant(updated.getMedicalHistory().getIsPregnant());
                    history.setNursing(updated.getMedicalHistory().getIsNursing());
                    history.setTakingBirthControl(updated.getMedicalHistory().getIsTakingBirthControl());

                    // Appointments, records and invoices may hold their own copy of this patient, so update those too
                    repository.syncPatientCopies(selected);

                    // Redraws the patients table and tells the other screens to refresh their patient names
                    showPatients();
                    repository.notifyDataChanged();

                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Update Successful");
                    alert.setHeaderText("Patient Updated");
                    alert.setContentText(
                            selected.getFullName() + " has been updated successfully."
                    );
                    alert.showAndWait();

                } else {
                    showError("The patient could not be updated.");
                }

            } catch (SQLException e) {
                e.printStackTrace();
                showError("Unable to update the patient in the database.");

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            }
        });
    }

    // Finds the patient whose full name matches the name of the selected table row
    private Patient findPatientByName(String patientName) {
        for (Patient patient : repository.getPatients()) {
            if (patient.getFullName().equals(patientName)) {
                return patient;
            }
        }
        return null;
    }

    // Splits the text of the Province / Zip field into the province and the ZIP code
    // Index 0 of the returned array is the province and index 1 is the ZIP code (empty if there is none)
    private String[] splitProvinceAndZip(String provinceZipText) {
        String provinceZip = "";

        if (provinceZipText != null) {
            provinceZip = provinceZipText.trim();
        }

        String province = provinceZip;
        String zipCode = "";

        // Splits the String when it encounters whitespaces (spaces, tabs)
        String[] parts = provinceZip.split("\\s+");

        // Check if the last part is a 4-digit ZIP code
        if (parts.length > 1 && parts[parts.length - 1].matches("\\d{4}")) {
            zipCode = parts[parts.length - 1];

            // Remove the ZIP code from the province name
            province = provinceZip.replace(zipCode, "").trim();
        }

        return new String[]{province, zipCode};
    }

    // Deletes a patient from MySQL and from the repository.
    // A patient that still has appointments, dental records or invoices cannot be deleted.
    private void handleDeletePatient(String patientName) {
        Patient patient = null;

        for (Patient p : repository.getPatients()) {
            if (p.getFullName().equals(patientName)) {
                patient = p;
                break;
            }
        }

        if (patient == null) {
            showError("The selected patient could not be found.");
            return;
        }

        int links = repository.countLinks(patient);

        if (links > 0) {
            new Alert(Alert.AlertType.WARNING,
                    "This patient cannot be deleted because " + links
                            + " appointment, record or invoice entries still use it.").showAndWait();
            return;
        }

        try {
            if (patientDAO.delete(patient.getPersonID())) {
                repository.removePatient(patient);
                showPatients();
            } else {
                showError("The patient could not be deleted.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showError("Unable to delete the patient from the database.");

        } catch (IllegalStateException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        }
    }

    private void handleClinicalProfile(String patientName) {
        for (Patient patient : repository.getPatients()) {
            if (patient.getFullName().equals(patientName)) {

                PatientClinicalProfileDialog dialog = new PatientClinicalProfileDialog();

                dialog.getPatientHeaderLabel().setText(
                        patient.getFullName()
                );

                MedicalHistory history = patient.getMedicalHistory();

                dialog.getHistorySummaryLabel().setText(
                        "Blood Type: " + (patient.getBloodType().isEmpty() ? "—" : patient.getBloodType())
                                + " | Smoking: " + (history.getSmokingStatus() ? "Yes" : "No")
                                + " | Alcohol: " + (history.getAlcoholUse() ? "Yes" : "No")
                                + "\nPregnant: " + (history.getIsPregnant() ? "Yes" : "No")
                                + " | Nursing: " + (history.getIsNursing() ? "Yes" : "No")
                                + " | Birth Control: " + (history.getIsTakingBirthControl() ? "Yes" : "No")
                                + "\nFamily History: " + history.getFamilyMedicalHistory()
                                + "\nAdditional Notes: " + history.getAdditionalNotes()
                );
                dialog.getHistorySummaryLabel().setWrapText(true);

                dialog.getHistorySummaryLabel().setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);

                MedicalHistoryController controller = new MedicalHistoryController(dialog, patient);

                dialog.showAndWait();

                return;
            }
        }
    }

    // Reads the patients from MySQL again, puts them in the repository, and redraws the table.
    // Used after a new patient is saved.
    private void loadPatients() {
        try {
            repository.loadPatients(patientDAO.getAllPatients());

            showPatients();

        } catch (SQLException e) {
            e.printStackTrace();

            showError("Unable to load patients from the database.");
        }
    }

    // Converts null values to empty strings to ensure that a missing String values is treated as
    // an empty String instead of remaining null to avoid NullPointerExceptions when performing
    // String operations
    private String nullToEmpty(String value) {
        if (value == null) {
            return "";
        }
        return value;
    }

    // Helper method display an error message to the User through an Alert dialog
    // Alert dialog - pre-built pop up window to display warnings and errors to the user
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Database Error");
        alert.setHeaderText("Patient Management Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

}