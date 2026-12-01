package dentalclinic.controller;

import dentalclinic.view.dialog.AddPatientDialog;
import dentalclinic.view.dialog.PatientClinicalProfileDialog;
import javafx.scene.control.Alert;
import dentalclinic.model.actors.Patient;
import java.util.ArrayList;
import java.util.List;

import dentalclinic.view.PatientsView;

import java.sql.SQLException;
import dentalclinic.view.PatientsView;
import java.time.LocalDate;

import dentalclinic.database.PatientDAO;
import java.sql.SQLException;

import dentalclinic.model.history.MedicalHistory;
import dentalclinic.controller.MedicalHistoryController;

public class PatientController {
    private final PatientsView view;

    private final PatientDAO patientDAO = new PatientDAO();
    private final List<Patient> patients = new ArrayList<>();

    public PatientController(PatientsView view) {
        this.view = view;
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

        loadPatients();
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
                LocalDate dateOfBirth = dialog.getDobPicker().getValue();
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

                String guardianName = dialog.getGuardianNameField().getText();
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

                    // Refresh patient list from database
                    loadPatients();

                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Registration Successful");
                    alert.setHeaderText("Patient Registered");
                    alert.setContentText(
                            firstName + " " + lastName + " has been registered successfully."
                    );
                    alert.showAndWait();

                    System.out.println("Guardian Name: " + guardianName);

                } catch (SQLException | IllegalArgumentException e) {
                    e.printStackTrace();
                    showError("Unable to register patient. Please check the information and try again.");
                }
            }
        });
    }


    // Filters the patient table based on the entered name.
    private void handleSearch(String keyword) {
        String searchText = keyword.toLowerCase().trim();

        List<String> results = new ArrayList<>();

        for (Patient patient : patients) {
            if (patient.getFullName().toLowerCase().contains(searchText)) {
                results.add(patient.getPersonID()
                        + " | " + patient.getFullName()
                        + " | " + nullToEmpty(patient.getSex())
                        + " | " + patient.getDateOfBirth()
                        + " | " + nullToEmpty(patient.getBloodType())
                        + " | " + nullToEmpty(patient.getContactNumber())
                        + " | " + nullToEmpty(patient.getEmail())
                        + " | " + nullToEmpty(patient.getCity()));
            }
        }

        view.getPatientsTable().getItems().setAll(results);
    }
    // Removes a patient from the in-memory patient list.
    private void handleDeletePatient(String patientName) {

        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getFullName().equals(patientName)) {
                patients.remove(i);
                break;
            }
        }

        // Refreshes the table using the current search keyword.
        handleSearch(view.getSearchField().getText());
    }



    private void handleClinicalProfile(String patientName) {
        for (Patient patient : patients) {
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

    private void loadPatients() {
        try {
            patients.clear();
            patients.addAll(patientDAO.getAllPatients());

            handleSearch(view.getSearchField().getText());

            System.out.println("Patients loaded: " + patients.size());

        } catch (SQLException e) {
            e.printStackTrace();

            showError("Unable to load patients from the database.");
        }
    }
    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    //helper
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Database Error");
        alert.setHeaderText("Patient Management Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

}