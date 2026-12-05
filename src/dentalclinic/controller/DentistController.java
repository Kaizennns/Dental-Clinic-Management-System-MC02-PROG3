package dentalclinic.controller;

import dentalclinic.model.actors.Dentist;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.DentistsView;
import dentalclinic.view.dialog.DentistDialog;
import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class DentistController {

    private final DentistsView view;
    private final ClinicRepository repository;

    public DentistController(DentistsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        this.repository.addChangeListener(() -> handleSearch(view.getSearchField().getText()));

        view.getAddDentistBtn().setOnAction(e -> handleAddDentist());
        view.getSearchField().textProperty().addListener((obs, oldVal, newVal) -> handleSearch(newVal));
        view.setOnEditAction(this::handleEditDentist);
        view.setOnDeleteAction(this::handleDeleteDentist);

        showDentists(repository.getDentists());
    }

    private void showDentists(ArrayList<Dentist> dentistList) {
        ArrayList<String> dentistRows = new ArrayList<>();
        for (Dentist dentist : dentistList) {
            dentistRows.add(formatDentistRow(dentist));
        }
        view.getDentistsTable().getItems().setAll(dentistRows);
    }

    private String formatDentistRow(Dentist dentist) {
        return dentist.getPersonID() + " | "
                + dentist.getFullName() + " | "
                + dentist.getDateOfBirth() + " | "
                + dentist.getSex() + " | "
                + dentist.getLicenseNumber() + " | "
                + dentist.getSpecialization() + " | "
                + dentist.getContactNumber() + " | "
                + dentist.getEmail();
    }

    private void handleAddDentist() {
        DentistDialog dialog = new DentistDialog();

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            String firstName = dialog.getFirstNameField().getText();
            String middleName = dialog.getMiddleNameField().getText();
            String lastName = dialog.getLastNameField().getText();
            String contact = dialog.getContactNumberField().getText();
            String email = dialog.getEmailField().getText();
            LocalDate dob = dialog.getDateOfBirthPicker().getValue();
            String sexValue = dialog.getSexBox().getValue();
            String licenseNumber = dialog.getLicenseNumberField().getText();
            String specialization = dialog.getSpecializationField().getText();

            if (firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || licenseNumber == null || licenseNumber.isBlank()) {
                new Alert(Alert.AlertType.WARNING, "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                Dentist draft = new Dentist(
                        0, firstName, middleName, lastName,
                        contact, email, dob, sexValue,
                        licenseNumber, specialization
                );

                repository.registerDentist(draft);
                new Alert(Alert.AlertType.INFORMATION, "Dentist saved successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Unable to save the dentist.").showAndWait();
            }
        });
    }

    private void handleSearch(String keyword) {
        showDentists(repository.searchDentists(keyword));
    }

    private void handleEditDentist(String dentistInfo) {
        if (dentistInfo == null || dentistInfo.isEmpty()) return;

        int dentistID = Integer.parseInt(dentistInfo.split(" \\| ")[0]);
        Dentist selected = repository.findDentistById(dentistID);
        if (selected == null) return;

        DentistDialog dialog = new DentistDialog();
        dialog.populateFields(selected);

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            String firstName = dialog.getFirstNameField().getText();
            String middleName = dialog.getMiddleNameField().getText();
            String lastName = dialog.getLastNameField().getText();
            String contact = dialog.getContactNumberField().getText();
            String email = dialog.getEmailField().getText();
            LocalDate dob = dialog.getDateOfBirthPicker().getValue();
            String sexValue = dialog.getSexBox().getValue();
            String licenseNumber = dialog.getLicenseNumberField().getText();
            String specialization = dialog.getSpecializationField().getText();

            if (firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || licenseNumber == null || licenseNumber.isBlank()) {
                new Alert(Alert.AlertType.WARNING, "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                Dentist updated = new Dentist(
                        selected.getPersonID(), firstName, middleName, lastName,
                        contact, email, dob, sexValue,
                        licenseNumber, specialization
                );

                repository.updateDentist(selected, updated);
                new Alert(Alert.AlertType.INFORMATION, "Dentist updated successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Unable to update the dentist.").showAndWait();
            }
        });
    }

    private void handleDeleteDentist(String dentistInfo) {
        if (dentistInfo == null || dentistInfo.isEmpty()) return;

        try {
            int dentistID = Integer.parseInt(dentistInfo.split(" \\| ")[0]);
            Dentist selected = repository.findDentistById(dentistID);
            if (selected == null) return;

            repository.deleteDentist(selected);
            new Alert(Alert.AlertType.INFORMATION, "Dentist deleted successfully!").showAndWait();

        } catch (IllegalArgumentException | IllegalStateException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "The dentist could not be deleted.").showAndWait();
        }
    }
}