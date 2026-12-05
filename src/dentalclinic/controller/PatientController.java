package dentalclinic.controller;

import dentalclinic.database.PatientDAO;
import dentalclinic.model.actors.Patient;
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

        // Listens for changes in the patient search field.
        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> handleSearch(newValue)
        );

        // Handles patient deletion requests from the table.
        view.setOnDeleteAction(patientName -> handleDeletePatient(patientName));

        // Handles requests to view a patient's clinical profile.
        view.setOnClinicalProfileAction(
                patientName -> handleClinicalProfile(patientName)
        );

        // The repository was already filled at startup, so just show what it holds
        handleSearch(view.getSearchField().getText());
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


    // Filters the patient table using the repository's search (name, email or contact number).
    private void handleSearch(String keyword) {
        ArrayList<String> results = new ArrayList<>();

        // Loop through our ArrayList of patient objects that matches the search keyword
        for (Patient patient : repository.searchPatients(keyword)) {
            results.add(patient.getPersonID()
                    + " | " + patient.getFullName()
                    + " | " + nullToEmpty(patient.getSex())
                    + " | " + patient.getDateOfBirth()
                    + " | " + nullToEmpty(patient.getBloodType())
                    + " | " + nullToEmpty(patient.getContactNumber())
                    + " | " + nullToEmpty(patient.getEmail())
                    + " | " + nullToEmpty(patient.getCity()));
        }

        view.getPatientsTable().getItems().setAll(results);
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
                handleSearch(view.getSearchField().getText());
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

                PatientClinicalProfileDialog dialog =
                        new PatientClinicalProfileDialog();

                dialog.getPatientHeaderLabel().setText(
                        patient.getFullName()
                );

                MedicalHistoryController controller =
                        new MedicalHistoryController(dialog, patient);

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

            handleSearch(view.getSearchField().getText());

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