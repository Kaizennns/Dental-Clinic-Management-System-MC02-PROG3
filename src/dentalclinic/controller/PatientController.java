package dentalclinic.controller;

import dentalclinic.view.dialog.AddPatientDialog;

import dentalclinic.model.actors.Patient;
import java.util.ArrayList;
import java.util.List;

import dentalclinic.view.PatientsView;
import java.time.LocalDate;

public class PatientController {
    private final PatientsView view;

    // Temporarily stores registered patients in memory.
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
                String provinceZip = dialog.getProvinceZipField().getText();
                String province = provinceZip;
                String zipCode = "";
                String guardianName = dialog.getGuardianNameField().getText();
                String emergencyContact = dialog.getEmergencyContactField().getText();
                String emergencyPhone = dialog.getEmergencyPhoneField().getText();

                boolean isPregnant = dialog.getIsPregnantCheck().isSelected();
                boolean isTakingBirthControl = dialog.getIsTakingBirthControlCheck().isSelected();
                boolean isNursing = dialog.getIsNursingCheck().isSelected();

                String smokingStatus = dialog.getSmokingStatusBox().getValue();
                String alcoholUse = dialog.getAlcoholUseBox().getValue();
                String familyHistoryNotes = dialog.getFamilyHistoryNotesField().getText();

                // Create a Patient object using the retrieved information.
                Patient patient = new Patient(
                    0, // temp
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
                    emergencyPhone
                );
                // Store the newly registered patient in the list.
                patients.add(patient);

                // Adds the patient's name to the table.
                handleSearch(view.getSearchField().getText());

                // Update the total number of registered patients.
                view.getPatientCountLabel().setText(
                    patients.size() + (patients.size() == 1 ? " patient" : " patients")
                );

                // Display patient information
                System.out.println("First Name: " + firstName);
                System.out.println("Middle Name: " + middleName);
                System.out.println("Last Name: " + lastName);

                System.out.println("Sex: " + sex);
                System.out.println("Date of Birth: " + dateOfBirth);
                System.out.println("Blood Type: " + bloodType);

                System.out.println("Contact Number: " + contactNumber);
                System.out.println("Email: " + email);
                System.out.println("Occupation: " + occupation);


                System.out.println("Street Address: " + streetAddress);
                System.out.println("City: " + city);
                System.out.println("Province / ZIP: " + provinceZip);

                System.out.println("Guardian Name: " + guardianName);
                System.out.println("Emergency Contact: " + emergencyContact);
                System.out.println("Emergency Phone: " + emergencyPhone);

                System.out.println("Pregnant: " + isPregnant);
                System.out.println("Taking Birth Control: " + isTakingBirthControl);
                System.out.println("Nursing: " + isNursing);

                System.out.println("Smoking Status: " + smokingStatus);
                System.out.println("Alcohol Use: " + alcoholUse);
                System.out.println("Family History: " + familyHistoryNotes);
            }
        });
    }
                
               // Filters the patient table based on the entered name.
            private void handleSearch(String keyword) {
                String searchText = keyword.toLowerCase().trim();

                List<String> results = new ArrayList<>();

                for (Patient patient : patients) {
                    if (patient.getFullName().toLowerCase().contains(searchText)) {
                        results.add(patient.getFullName());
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

                    // Updates the patient count after deletion.
                    view.getPatientCountLabel().setText(
                        patients.size() + (patients.size() == 1 ? " patient" : " patients")
                    );

                    // Refreshes the table using the current search keyword.
                    handleSearch(view.getSearchField().getText());
                }

                       

                    // Finds the selected patient when the Clinical Profile button is clicked.
                    private void handleClinicalProfile(String patientName) {

                        for (Patient patient : patients) {
                            if (patient.getFullName().equals(patientName)) {

                                System.out.println("Clinical Profile");
                                System.out.println("Patient ID: " + patient.getPersonID());
                                System.out.println("Name: " + patient.getFullName());
                                System.out.println("Age: " + patient.getAge());
                                System.out.println("Sex: " + patient.getSex());
                                System.out.println("Blood Type: " + patient.getBloodType());

                                break;
                            }
                        }
                    }

}
