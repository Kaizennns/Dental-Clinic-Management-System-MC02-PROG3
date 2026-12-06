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

    // Handles database operations involving patient records.
    private final PatientDAO patientDAO = new PatientDAO();

    // All patients are kept here, shared with the other controllers
    private final ClinicRepository repository;

    public PatientController(PatientsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;
        // Connects the Add Patient button to the patient registration handler.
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

          // Displays the patients already loaded in the repository.
        handleSearch(view.getSearchField().getText());
    }

    // Handles the registration of a new patient.
    private void handleAddPatient() {
        AddPatientDialog dialog = new AddPatientDialog();

        // Waits for the user to submit or close the registration dialog.
        dialog.showAndWait().ifPresent(response -> {
            if (response == dialog.getRegisterBtnType()) {

                // Retrieve patient information entered in the dialog.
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

                // Separate the province and four-digit ZIP code from the input.
                String provinceZip = dialog.getProvinceZipField().getText().trim();
                String province = provinceZip;
                String zipCode = "";

                String[] parts = provinceZip.split("\\s+");
                // Check whether the last part of the input is a four-digit ZIP code.
                if (parts.length > 1 && parts[parts.length - 1].matches("\\d{4}")) {
                    zipCode = parts[parts.length - 1];
                    province = provinceZip.substring(
                            0, provinceZip.lastIndexOf(zipCode)
                    ).trim();
                }

                String emergencyContact = dialog.getEmergencyContactField().getText();
                String emergencyPhone = dialog.getEmergencyPhoneField().getText();

                 // Retrieve the patient's selected medical information.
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
                     // Create a Patient object using the information entered by the user.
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

                    // Notify the user that registration was successful.
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Registration Successful");
                    alert.setHeaderText("Patient Registered");
                    alert.setContentText(
                            firstName + " " + lastName + " has been registered successfully."
                    );
                    alert.showAndWait();

                } catch (SQLException | IllegalArgumentException e) {
                    // Handle database or validation errors during registration.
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
            // Convert each patient object into a formatted String for the table.
            results.add(patient.getPersonID()
                    + " | " + patient.getFullName()
                    + " | " + nullToEmpty(patient.getSex())
                    + " | " + patient.getDateOfBirth()
                    + " | " + nullToEmpty(patient.getBloodType())
                    + " | " + nullToEmpty(patient.getContactNumber())
                    + " | " + nullToEmpty(patient.getEmail())
                    + " | " + nullToEmpty(patient.getCity()));
        }
        // Display the filtered patient records in the table.
        view.getPatientsTable().getItems().setAll(results);
    }

    // Deletes a patient from MySQL and from the repository.
    // A patient that still has appointments, dental records or invoices cannot be deleted.
    private void handleDeletePatient(String patientName) {
        Patient patient = null;

        // Find the selected patient using their full name.
        for (Patient p : repository.getPatients()) {
            if (p.getFullName().equals(patientName)) {
                patient = p;
                break;
            }
        }
        // Stop if the selected patient cannot be found.
        if (patient == null) {
            showError("The selected patient could not be found.");
            return;
        }
        // Check whether the patient is still connected to appointments, records, or invoices.
        int links = repository.countLinks(patient);

         // Prevent deletion if the patient still has related records.
        if (links > 0) {
            new Alert(Alert.AlertType.WARNING,
                    "This patient cannot be deleted because " + links
                            + " appointment, record or invoice entries still use it.").showAndWait();
            return;
        }

        try {
            // Delete the patient from the database using their unique ID.
            if (patientDAO.delete(patient.getPersonID())) {
                // Remove the deleted patient from the repository.
                repository.removePatient(patient);
                // Refresh the patient table.
                handleSearch(view.getSearchField().getText());
            } else {
                showError("The patient could not be deleted.");
            }

        } catch (SQLException e) {
             // Handle database errors during deletion.
            e.printStackTrace();
            showError("Unable to delete the patient from the database.");

        } catch (IllegalStateException e) {
            // Display a warning if the repository prevents the deletion.
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        }
    }
    // Opens the clinical profile dialog of the selected patient
    private void handleClinicalProfile(String patientName) {
         // Find the selected patient in the repository.
        for (Patient patient : repository.getPatients()) {
            if (patient.getFullName().equals(patientName)) {
                // Create the clinical profile dialog.
                PatientClinicalProfileDialog dialog =
                        new PatientClinicalProfileDialog();
                 // Display the selected patient's name in the dialog header.
                dialog.getPatientHeaderLabel().setText(
                        patient.getFullName()
                );
                // Connect the dialog to its medical history controller.
                MedicalHistoryController controller =
                        new MedicalHistoryController(dialog, patient);
                // Display the clinical profile dialog.
                dialog.showAndWait();

                return;
            }
        }
    }

    // Reads the patients from MySQL again, puts them in the repository, and redraws the table.
    // Used after a new patient is saved.
    private void loadPatients() {
        try {
            // Retrieve all patients from MySQL and update the repository.
            repository.loadPatients(patientDAO.getAllPatients());
            // Refresh the patient table using the current search keyword.
            handleSearch(view.getSearchField().getText());

        } catch (SQLException e) {
             // Handle errors encountered while retrieving patient records.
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