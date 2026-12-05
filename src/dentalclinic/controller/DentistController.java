
package dentalclinic.controller;

import dentalclinic.model.actors.Dentist;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.DentistsView;
import dentalclinic.view.dialog.DentistDialog;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;


// Connects the Dentists screen to the repository and handles dentist operations.
public class DentistController {

    private final DentistsView view;
    private final ClinicRepository repository;


    public DentistController(DentistsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        // Refreshes the table whenever the repository's data changes.
        this.repository.addChangeListener(
                () -> handleSearch(view.getSearchField().getText()));

        view.getAddDentistBtn().setOnAction(e -> handleAddDentist());

        // Listens for changes in the dentist search field.
        view.getSearchField().textProperty().addListener(
                (obs, oldVal, newVal) -> handleSearch(newVal));

        view.setOnEditAction(this::handleEditDentist);
        view.setOnDeleteAction(this::handleDeleteDentist);

        // Displays all dentists when the screen is first opened.
        showDentists(repository.getDentists());
    }

    // Fills the table with the dentists from the provided list.
    private void showDentists(ArrayList<Dentist> dentistList) {
        ArrayList<String> dentistRows = new ArrayList<>();

        for (Dentist dentist : dentistList) {
            dentistRows.add(formatDentistRow(dentist));
        }

        view.getDentistsTable().getItems().setAll(dentistRows);
    }

    // Converts a dentist's information into one formatted table row.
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

    // Opens the dialog for registering a new dentist.
    private void handleAddDentist() {
        DentistDialog dialog = new DentistDialog();

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            // Retrieves the dentist's personal and professional information.
            String firstName = dialog.getFirstNameField().getText();
            String middleName = dialog.getMiddleNameField().getText();
            String lastName = dialog.getLastNameField().getText();
            String contact = dialog.getContactNumberField().getText();
            String email = dialog.getEmailField().getText();
            LocalDate dob = dialog.getDateOfBirthPicker().getValue();
            String sexValue = dialog.getSexBox().getValue();
            String licenseNumber = dialog.getLicenseNumberField().getText();
            String specialization = dialog.getSpecializationField().getText();

            // Checks whether all required fields have been completed.
            if (firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || licenseNumber == null || licenseNumber.isBlank()) {
                new Alert(Alert.AlertType.WARNING,
                        "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                // Creates a dentist with a temporary ID of 0.
                Dentist draft = new Dentist(
                        0,
                        firstName,
                        middleName,
                        lastName,
                        contact,
                        email,
                        dob,
                        sexValue,
                        licenseNumber,
                        specialization
                );

                // Registers the dentist and saves the information through the repository.
                repository.registerDentist(draft);

                new Alert(Alert.AlertType.INFORMATION,
                        "Dentist saved successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();

            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR,
                        "Unable to save the dentist.").showAndWait();
            }
        });
    }

    // Shows only the dentists whose information matches the search text.
    private void handleSearch(String keyword) {
        showDentists(repository.searchDentists(keyword));
    }

    // Opens the dialog for editing an existing dentist.
    private void handleEditDentist(String dentistInfo) {
        if (dentistInfo == null || dentistInfo.isEmpty()) {
            return;
        }

        // The first piece of a table row is the dentist's ID.
        int dentistID = Integer.parseInt(dentistInfo.split(" \\| ")[0]);
        Dentist selected = repository.findDentistById(dentistID);

        if (selected == null) {
            return;
        }

        // The dialog starts with the dentist's current information.
        DentistDialog dialog = new DentistDialog();
        dialog.populateFields(selected);

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            // Retrieves the updated information entered in the form.
            String firstName = dialog.getFirstNameField().getText();
            String middleName = dialog.getMiddleNameField().getText();
            String lastName = dialog.getLastNameField().getText();
            String contact = dialog.getContactNumberField().getText();
            String email = dialog.getEmailField().getText();
            LocalDate dob = dialog.getDateOfBirthPicker().getValue();
            String sexValue = dialog.getSexBox().getValue();
            String licenseNumber = dialog.getLicenseNumberField().getText();
            String specialization = dialog.getSpecializationField().getText();

            // Checks whether all required fields have been completed.
            if (firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || licenseNumber == null || licenseNumber.isBlank()) {
                new Alert(Alert.AlertType.WARNING,
                        "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                // Creates an updated dentist while keeping the original ID.
                Dentist updated = new Dentist(
                        selected.getPersonID(),
                        firstName,
                        middleName,
                        lastName,
                        contact,
                        email,
                        dob,
                        sexValue,
                        licenseNumber,
                        specialization
                );

                // Saves the changes through the repository and updates its stored dentist.
                repository.updateDentist(selected, updated);

                new Alert(Alert.AlertType.INFORMATION,
                        "Dentist updated successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();

            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR,
                        "Unable to update the dentist.").showAndWait();
            }
        });
    }

    // Deletes an existing dentist.
    private void handleDeleteDentist(String dentistInfo) {
        if (dentistInfo == null || dentistInfo.isEmpty()) {
            return;
        }

        try {
            // Gets the dentist's ID from the selected table row.
            int dentistID = Integer.parseInt(dentistInfo.split(" \\| ")[0]);
            Dentist selected = repository.findDentistById(dentistID);

            if (selected == null) {
                return;
            }

            // The repository checks whether the dentist is still referenced by appointments or records.
            repository.deleteDentist(selected);

            new Alert(Alert.AlertType.INFORMATION,
                    "Dentist deleted successfully!").showAndWait();

        } catch (IllegalArgumentException | IllegalStateException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "The dentist could not be deleted.").showAndWait();
        }
    }
}
