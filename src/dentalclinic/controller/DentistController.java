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

        // Runs the method for adding a dentist when the Add Dentist button is clicked
        view.getAddDentistBtn().setOnAction(e -> handleAddDentist());

        // Refreshes the dentists table whenever the user types in the search field
        view.getSearchField().textProperty().addListener((observable, oldValue, newValue) -> showDentists());

        // Connects the edit and delete actions in the view to their corresponding controller methods
        view.setOnEditAction(row -> handleEditDentist(row));
        view.setOnDeleteAction(row -> handleDeleteDentist(row));

        // Initially loads the dentists into the table
        showDentists();
    }

    // Displays an alert message to the user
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
        // Retrieves the keyword entered by the user in the search field
        String keyword = view.getSearchField().getText();
        ArrayList<String> rows = new ArrayList<>();

        // Loops through the dentists returned by the repository's search method
        for (Dentist dentist : repository.searchDentists(keyword)) {

            // Displays a dash if the dentist's date of birth has not been recorded
            String dateOfBirth = "—";
            if (dentist.getDateOfBirth() != null) {
                dateOfBirth = dentist.getDateOfBirth().toString();
            }

            // Combines the dentist's information into one String separated by |
            // Uses the show() method to display a dash for empty optional values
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

        // Displays the matching dentist rows in the table
        view.getDentistsTable().getItems().setAll(rows);
    }

    // Retrieves a Dentist object using the ID from the selected table row
    // The first piece of a table row is the dentist's ID
    private Dentist findDentistByRow(String row) {
        // Extracts the dentist ID from the first column and converts it from String into an integer
        int dentistID = Integer.parseInt(row.split(" \\| ")[0].trim());

        // Finds and returns the actual Dentist object from the repository
        return repository.findDentistById(dentistID);
    }

    // Handles the process of adding a new dentist
    // This is what runs when the user clicks the Add Dentist button
    private void handleAddDentist() {
        DentistDialog dialog = new DentistDialog();

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            try {
                // Creates a new Dentist object using the information entered by the user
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

                // Saves the dentist in the database and retrieves the generated ID
                int generatedID = dentistDAO.insert(dentist);

                if (generatedID > 0) {
                    // Creates the same dentist again, now with the ID generated by MySQL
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

                    // Adds the saved dentist to the repository and refreshes the table
                    repository.addDentist(saved);
                    showDentists();
                    showAlert(Alert.AlertType.INFORMATION, "Dentist saved successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Unable to save the dentist.");
                }

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());

            } catch (SQLException e) {
                // This may happen if the license number or email is already being used
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR,
                        "Unable to save the dentist. The license number or email may already be used.");
            }
        });
    }

    // Handles the process of editing an existing dentist
    // This is what runs when the user selects the edit action for a dentist
    private void handleEditDentist(String row) {
        Dentist dentist = null;

        try {
            // Retrieves the actual Dentist object using the selected table row
            dentist = findDentistByRow(row);
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

        // Checks if the selected dentist exists in the repository
        if (dentist == null) {
            showAlert(Alert.AlertType.ERROR, "The selected dentist could not be found.");
            return;
        }

        // The dialog starts with the dentist's current information
        DentistDialog dialog = new DentistDialog();
        dialog.populateFields(dentist);

        Dentist selected = dentist;

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            try {
                // Creates a new Dentist object using the updated information from the dialog
                // The Dentist class checks every value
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

                // Updates the dentist's information in the database
                if (dentistDAO.update(updated)) {
                    // Saved in MySQL, so change the dentist in the repository too
                    // The same object is kept because appointments point to it
                    selected.setFirstName(updated.getFirstName());
                    selected.setMiddleName(updated.getMiddleName());
                    selected.setLastName(updated.getLastName());
                    selected.setContactNumber(updated.getContactNumber());
                    selected.setEmail(updated.getEmail());
                    selected.setDateOfBirth(updated.getDateOfBirth());
                    selected.setSex(updated.getSex());
                    selected.setLicenseNumber(updated.getLicenseNumber());
                    selected.setSpecialization(updated.getSpecialization());

                    // Refreshes the table to display the updated dentist information
                    showDentists();
                    showAlert(Alert.AlertType.INFORMATION, "Dentist updated successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Unable to update the dentist.");
                }

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());

            } catch (SQLException e) {
                // This may happen if the license number or email is already being used
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Unable to update the dentist. The license number or email may already be used.");
            }
        });
    }

    // Handles the process of deleting an existing dentist
    // This is what runs when the user selects the delete action for a dentist
    private void handleDeleteDentist(String row) {
        try {
            // Retrieves the actual Dentist object using the selected table row
            Dentist dentist = findDentistByRow(row);

            // Checks if the selected dentist exists in the repository
            if (dentist == null) {
                showAlert(Alert.AlertType.ERROR, "The selected dentist could not be found.");
                return;
            }

            // Referential integrity: a dentist used by appointments or records cannot be deleted
            // Checks how many appointment or dental record entries are linked to this dentist
            int links = repository.countLinks(dentist);

            if (links > 0) {
                showAlert(Alert.AlertType.WARNING, "This dentist cannot be deleted because " + links + " appointment or record entries still use it.");
                return;
            }

            // Delete in MySQL first, then in the repository
            if (dentistDAO.delete(dentist.getPersonID())) {
                repository.removeDentist(dentist);
                showDentists();
                showAlert(Alert.AlertType.INFORMATION, "Dentist archived successfully!");
            } else {

                showAlert(Alert.AlertType.ERROR, "The dentist could not be deleted.");
            }

        } catch (NumberFormatException e) {
            // If the dentist ID from the selected row is not a valid number, show an alert error
            showAlert(Alert.AlertType.ERROR, "Invalid dentist ID.");

        } catch (SQLException e) {
            e.printStackTrace();
            // Archived appointments and records are hidden but still in MySQL, so they can still block the delete
            showAlert(Alert.AlertType.ERROR, "Unable to delete the dentist. Archived appointments or records may still use this dentist.");

        } catch (IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, e.getMessage());
        }
    }
}