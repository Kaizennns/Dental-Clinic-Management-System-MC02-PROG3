package dentalclinic.controller;

import dentalclinic.database.DentistDAO;
import dentalclinic.model.actors.Dentist;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.DentistsView;
import dentalclinic.view.dialog.DentistDialog;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.util.ArrayList;

// Connects the Dentists screen to the repository and the database
public class DentistController {

    private final DentistsView view;
    private final ClinicRepository repository;
    private final DentistDAO dentistDAO = new DentistDAO();

    public DentistController(DentistsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        view.getAddDentistBtn().setOnAction(e -> handleAddDentist());

        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> showDentists());

        view.setOnEditAction(row -> handleEditDentist(row));
        view.setOnDeleteAction(row -> handleDeleteDentist(row));

        showDentists();
    }

    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // An empty value is shown as a dash in the table
    private String show(String text) {
        if (text == null || text.isEmpty()) {
            return "—";
        }
        return text;
    }

    // Fills the table with the dentists that match the search text
    private void showDentists() {
        String keyword = view.getSearchField().getText();
        ArrayList<String> rows = new ArrayList<>();

        for (Dentist dentist : repository.searchDentists(keyword)) {
            String dateOfBirth = "—";
            if (dentist.getDateOfBirth() != null) {
                dateOfBirth = dentist.getDateOfBirth().toString();
            }

            String row = dentist.getPersonID()
                    + " | " + dentist.getFullName()
                    + " | " + show(dentist.getSex())
                    + " | " + dateOfBirth
                    + " | " + show(dentist.getContactNumber())
                    + " | " + show(dentist.getEmail())
                    + " | " + dentist.getLicenseNumber()
                    + " | " + show(dentist.getSpecialization());

            rows.add(row);
        }

        view.getDentistsTable().getItems().setAll(rows);
    }

    // The first piece of a table row is the dentist's ID
    private Dentist findDentistByRow(String row) {
        int dentistID = Integer.parseInt(row.split(" \\| ")[0].trim());
        return repository.findDentistById(dentistID);
    }

    private void handleAddDentist() {
        DentistDialog dialog = new DentistDialog();

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            try {
                // The ID is 0 for now. MySQL gives the real one when the dentist is saved.
                Dentist dentist = new Dentist(
                        0,
                        dialog.getFirstNameField().getText(),
                        dialog.getMiddleNameField().getText(),
                        dialog.getLastNameField().getText(),
                        dialog.getContactNumberField().getText(),
                        dialog.getEmailField().getText(),
                        dialog.getDateOfBirthPicker().getValue(),
                        dialog.getSexBox().getValue(),
                        dialog.getLicenseNumberField().getText(),
                        dialog.getSpecializationField().getText());

                int generatedID = dentistDAO.insert(dentist);

                if (generatedID > 0) {
                    // The same dentist again, now with the ID from MySQL
                    Dentist saved = new Dentist(
                            generatedID,
                            dentist.getFirstName(),
                            dentist.getMiddleName(),
                            dentist.getLastName(),
                            dentist.getContactNumber(),
                            dentist.getEmail(),
                            dentist.getDateOfBirth(),
                            dentist.getSex(),
                            dentist.getLicenseNumber(),
                            dentist.getSpecialization());

                    repository.addDentist(saved);
                    showDentists();
                    showAlert(Alert.AlertType.INFORMATION, "Dentist saved successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Unable to save the dentist.");
                }

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR,
                        "Unable to save the dentist. The license number or email may already be used.");
            }
        });
    }

    private void handleEditDentist(String row) {
        Dentist dentist = null;

        try {
            dentist = findDentistByRow(row);
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

        if (dentist == null) {
            showAlert(Alert.AlertType.ERROR, "The selected dentist could not be found.");
            return;
        }

        // The dialog starts with the dentist's current information
        DentistDialog dialog = new DentistDialog();
        dialog.populateFields(dentist);

        // The lambda below needs a variable that does not change
        Dentist selected = dentist;

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            try {
                // Build the changed dentist first. The Dentist class checks every value.
                Dentist updated = new Dentist(
                        selected.getPersonID(),
                        dialog.getFirstNameField().getText(),
                        dialog.getMiddleNameField().getText(),
                        dialog.getLastNameField().getText(),
                        dialog.getContactNumberField().getText(),
                        dialog.getEmailField().getText(),
                        dialog.getDateOfBirthPicker().getValue(),
                        dialog.getSexBox().getValue(),
                        dialog.getLicenseNumberField().getText(),
                        dialog.getSpecializationField().getText());

                if (dentistDAO.update(updated)) {
                    // Saved in MySQL, so change the dentist in the repository too.
                    // The same object is kept because appointments point to it.
                    selected.setFirstName(updated.getFirstName());
                    selected.setMiddleName(updated.getMiddleName());
                    selected.setLastName(updated.getLastName());
                    selected.setContactNumber(updated.getContactNumber());
                    selected.setEmail(updated.getEmail());
                    selected.setDateOfBirth(updated.getDateOfBirth());
                    selected.setSex(updated.getSex());
                    selected.setLicenseNumber(updated.getLicenseNumber());
                    selected.setSpecialization(updated.getSpecialization());

                    showDentists();
                    showAlert(Alert.AlertType.INFORMATION, "Dentist updated successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Unable to update the dentist.");
                }

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR,
                        "Unable to update the dentist. The license number or email may already be used.");
            }
        });
    }

    private void handleDeleteDentist(String row) {
        try {
            Dentist dentist = findDentistByRow(row);

            if (dentist == null) {
                showAlert(Alert.AlertType.ERROR, "The selected dentist could not be found.");
                return;
            }

            // Referential integrity: a dentist used by appointments or records cannot be deleted
            int links = repository.countLinks(dentist);

            if (links > 0) {
                showAlert(Alert.AlertType.WARNING,
                        "This dentist cannot be deleted because " + links
                                + " appointment or record entries still use it.");
                return;
            }

            // Delete in MySQL first, then in the repository
            if (dentistDAO.delete(dentist.getPersonID())) {
                repository.removeDentist(dentist);
                showDentists();
                showAlert(Alert.AlertType.INFORMATION, "Dentist deleted successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "The dentist could not be deleted.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid dentist ID.");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to delete the dentist from the database.");

        } catch (IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, e.getMessage());
        }
    }
}