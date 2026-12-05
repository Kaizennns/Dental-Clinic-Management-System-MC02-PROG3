package dentalclinic.controller;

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
    private final ClinicRepository repository;

    public PatientController(PatientsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        this.repository.addChangeListener(this::handleFilterAndSearch);

        view.getAddPatientBtn().setOnAction(e -> handleAddPatient());
        view.getSearchField().textProperty().addListener((obs, oldVal, newVal) -> handleFilterAndSearch());
        view.getSexFilter().setOnAction(e -> handleFilterAndSearch());
        view.getBloodTypeFilter().setOnAction(e -> handleFilterAndSearch());

        view.setOnClinicalProfileAction(this::handleClinicalProfile);
        view.setOnEditAction(this::handleEditPatient);
        view.setOnDeleteAction(this::handleDeletePatient);

        handleFilterAndSearch();
    }

    private void showPatients(ArrayList<Patient> patientList) {
        ArrayList<String> patientRows = new ArrayList<>();
        for (Patient patient : patientList) {
            patientRows.add(formatPatientRow(patient));
        }
        view.getPatientsTable().getItems().setAll(patientRows);
    }

    private String formatPatientRow(Patient patient) {
        return patient.getPersonID() + " | "
                + patient.getFullName() + " | "
                + patient.getSex() + " | "
                + patient.getDateOfBirth() + " | "
                + patient.getBloodType() + " | "
                + patient.getContactNumber() + " | "
                + patient.getEmail() + " | "
                + patient.getCity();
    }

    private void handleFilterAndSearch() {
        String keyword = view.getSearchField().getText();
        String selectedSex = view.getSexFilter().getValue();
        String selectedBloodType = view.getBloodTypeFilter().getValue();

        String sexFilter = (selectedSex == null || selectedSex.equalsIgnoreCase("All sexes"))
                ? null : selectedSex;

        ArrayList<Patient> matching = repository.searchPatients(keyword, sexFilter);
        ArrayList<Patient> filtered = new ArrayList<>();

        for (Patient p : matching) {
            boolean matchesBlood = (selectedBloodType == null || selectedBloodType.equalsIgnoreCase("All blood types"))
                    || (p.getBloodType() != null && p.getBloodType().equalsIgnoreCase(selectedBloodType));
            if (matchesBlood) {
                filtered.add(p);
            }
        }
        showPatients(filtered);
    }

    private void handleAddPatient() {
        AddPatientDialog dialog = new AddPatientDialog();

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getRegisterBtnType()) return;

            String firstName = dialog.getFirstNameField().getText();
            String middleName = dialog.getMiddleNameField().getText();
            String lastName = dialog.getLastNameField().getText();
            String sex = dialog.getSexBox().getValue();
            LocalDate dob = dialog.getDateOfBirthPicker().getValue();
            String bloodType = dialog.getBloodTypeBox().getValue();
            String contact = dialog.getContactNumberField().getText();
            String email = dialog.getEmailField().getText();
            String occupation = dialog.getOccupationField().getText();
            String street = dialog.getStreetAddressField().getText();
            String city = dialog.getCityField().getText();
            String provZip = dialog.getProvinceZipField().getText();
            String guardian = dialog.getGuardianNameField().getText();
            String emergencyName = dialog.getEmergencyContactField().getText();
            String emergencyPhone = dialog.getEmergencyPhoneField().getText();

            boolean isPregnant = dialog.getIsPregnantCheck().isSelected();
            boolean isBirthControl = dialog.getIsTakingBirthControlCheck().isSelected();
            boolean isNursing = dialog.getIsNursingCheck().isSelected();

            String smokingVal = dialog.getSmokingStatusBox().getValue();
            boolean isSmoking = smokingVal != null && !smokingVal.equalsIgnoreCase("Never Smoker");

            String alcoholVal = dialog.getAlcoholUseBox().getValue();
            boolean isDrinking = alcoholVal != null && !alcoholVal.equalsIgnoreCase("None");

            String familyHistory = dialog.getFamilyHistoryNotesField().getText();

            if (firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || dob == null
                    || contact == null || contact.isBlank()) {
                new Alert(Alert.AlertType.WARNING, "Please complete all required fields (*).").showAndWait();
                return;
            }

            // Splits "Laguna 4025" into province ("Laguna") and zipCode ("4025") if digits are at the end
            String province = "";
            String zipCode = "";
            if (provZip != null && !provZip.isBlank()) {
                String trimmed = provZip.trim();
                String[] tokens = trimmed.split("\\s+");
                String lastToken = tokens[tokens.length - 1];
                if (lastToken.matches("^[0-9]{3,10}$")) {
                    zipCode = lastToken;
                    province = trimmed.substring(0, trimmed.length() - lastToken.length()).trim();
                } else {
                    province = trimmed;
                }
            }

            String combinedNotes = (guardian != null && !guardian.isBlank() && !guardian.equalsIgnoreCase("N/A"))
                    ? "Guardian: " + guardian.trim()
                    : "";

            try {
                Patient draft = new Patient(
                        0, firstName.trim(),
                        (middleName == null || middleName.isBlank()) ? null : middleName.trim(),
                        lastName.trim(), contact.trim(), email, dob, sex,
                        street, city, province, zipCode,
                        occupation, bloodType,
                        emergencyName, emergencyPhone,
                        0, familyHistory,
                        isSmoking, isDrinking,
                        isPregnant, isNursing, isBirthControl,
                        combinedNotes, 0.0
                );

                repository.registerPatient(draft);
                new Alert(Alert.AlertType.INFORMATION, "Patient registered successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Unable to save patient to the database.").showAndWait();
            }
        });
    }

    private void handleClinicalProfile(String patientFullName) {
        if (patientFullName == null || patientFullName.isBlank()) return;

        Patient selectedPatient = repository.findPatient(patientFullName);
        if (selectedPatient == null) return;

        PatientClinicalProfileDialog dialog = new PatientClinicalProfileDialog();
        new MedicalHistoryController(dialog, selectedPatient, repository);
        dialog.showAndWait();
    }

    private void handleEditPatient(String patientFullName) {
        if (patientFullName == null || patientFullName.isBlank()) return;

        Patient selected = repository.findPatient(patientFullName);
        if (selected == null) return;

        AddPatientDialog dialog = new AddPatientDialog();
        dialog.setTitle("Edit Patient");
        dialog.setHeaderText("Update Patient Information");

        dialog.getFirstNameField().setText(selected.getFirstName());
        dialog.getMiddleNameField().setText(selected.getMiddleName() != null ? selected.getMiddleName() : "");
        dialog.getLastNameField().setText(selected.getLastName());
        dialog.getSexBox().setValue(selected.getSex());
        dialog.getDateOfBirthPicker().setValue(selected.getDateOfBirth());
        if (selected.getBloodType() != null && !selected.getBloodType().isEmpty()) {
            dialog.getBloodTypeBox().setValue(selected.getBloodType());
        }
        dialog.getContactNumberField().setText(selected.getContactNumber());
        dialog.getEmailField().setText(selected.getEmail());
        dialog.getOccupationField().setText(selected.getOccupation());
        dialog.getStreetAddressField().setText(selected.getAddress());
        dialog.getCityField().setText(selected.getCity());
        String provZip = (selected.getProvince() + " " + selected.getZipCode()).trim();
        dialog.getProvinceZipField().setText(provZip);
        dialog.getEmergencyContactField().setText(selected.getEmergencyContactName());
        dialog.getEmergencyPhoneField().setText(selected.getEmergencyContactNumber());

        if (selected.getMedicalHistory() != null) {
            dialog.getIsPregnantCheck().setSelected(selected.getMedicalHistory().getIsPregnant());
            dialog.getIsTakingBirthControlCheck().setSelected(selected.getMedicalHistory().getIsTakingBirthControl());
            dialog.getIsNursingCheck().setSelected(selected.getMedicalHistory().getIsNursing());
            dialog.getSmokingStatusBox().setValue(selected.getMedicalHistory().getSmokingStatus() ? "Regular Smoker" : "Never Smoker");
            dialog.getAlcoholUseBox().setValue(selected.getMedicalHistory().getAlcoholUse() ? "Occasional / Social" : "None");
            dialog.getFamilyHistoryNotesField().setText(selected.getMedicalHistory().getFamilyMedicalHistory());
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getRegisterBtnType()) return;

            try {
                selected.setFirstName(dialog.getFirstNameField().getText());
                selected.setMiddleName(dialog.getMiddleNameField().getText());
                selected.setLastName(dialog.getLastNameField().getText());
                selected.setSex(dialog.getSexBox().getValue());
                selected.setDateOfBirth(dialog.getDateOfBirthPicker().getValue());
                selected.setBloodType(dialog.getBloodTypeBox().getValue());
                selected.setContactNumber(dialog.getContactNumberField().getText());
                selected.setEmail(dialog.getEmailField().getText());
                selected.setOccupation(dialog.getOccupationField().getText());
                selected.setAddress(dialog.getStreetAddressField().getText());
                selected.setCity(dialog.getCityField().getText());

                String updatedProvZip = dialog.getProvinceZipField().getText();
                if (updatedProvZip != null && !updatedProvZip.isBlank()) {
                    String trimmed = updatedProvZip.trim();
                    String[] tokens = trimmed.split("\\s+");
                    String lastToken = tokens[tokens.length - 1];
                    if (lastToken.matches("^[0-9]{3,10}$")) {
                        selected.setZipCode(lastToken);
                        selected.setProvince(trimmed.substring(0, trimmed.length() - lastToken.length()).trim());
                    } else {
                        selected.setProvince(trimmed);
                        selected.setZipCode("");
                    }
                } else {
                    selected.setProvince("");
                    selected.setZipCode("");
                }

                selected.setEmergencyContactName(dialog.getEmergencyContactField().getText());
                selected.setEmergencyContactNumber(dialog.getEmergencyPhoneField().getText());

                if (selected.getMedicalHistory() != null) {
                    selected.getMedicalHistory().setPregnant(dialog.getIsPregnantCheck().isSelected());
                    selected.getMedicalHistory().setTakingBirthControl(dialog.getIsTakingBirthControlCheck().isSelected());
                    selected.getMedicalHistory().setNursing(dialog.getIsNursingCheck().isSelected());

                    String smokingVal = dialog.getSmokingStatusBox().getValue();
                    selected.getMedicalHistory().setSmokingStatus(smokingVal != null && !smokingVal.equalsIgnoreCase("Never Smoker"));

                    String alcoholVal = dialog.getAlcoholUseBox().getValue();
                    selected.getMedicalHistory().setAlcoholUse(alcoholVal != null && !alcoholVal.equalsIgnoreCase("None"));

                    selected.getMedicalHistory().setFamilyMedicalHistory(dialog.getFamilyHistoryNotesField().getText());
                    repository.updatePatient(selected);
                }

                repository.notifyDataChanged();
                new Alert(Alert.AlertType.INFORMATION, "Patient updated successfully!").showAndWait();

            } catch (IllegalArgumentException | IllegalStateException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Unable to update patient medical history.").showAndWait();
            }
        });
    }

    private void handleDeletePatient(String patientFullName) {
        if (patientFullName == null || patientFullName.isBlank()) return;

        try {
            Patient selectedPatient = repository.findPatient(patientFullName);
            if (selectedPatient == null) return;

            repository.deletePatient(selectedPatient);
            new Alert(Alert.AlertType.INFORMATION, "Patient deleted successfully!").showAndWait();

        } catch (IllegalArgumentException | IllegalStateException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "The patient could not be deleted from the database.").showAndWait();
        }
    }
}