package dentalclinic.controller;

import dentalclinic.database.ClinicStaffDAO;
import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.StaffView;
import dentalclinic.view.dialog.StaffDialog;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.util.ArrayList;

// Connects the Clinic Staff screen to the repository and the database
public class StaffController {

    private final StaffView view;
    private final ClinicRepository repository;
    private final ClinicStaffDAO staffDAO = new ClinicStaffDAO();

    public StaffController(StaffView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        view.getAddStaffBtn().setOnAction(e -> handleAddStaff());

        // makes the staff table update live as the user types in the search box
        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> showStaff());

        // Defines what happens when the user clicks on edit and delete button
        view.setOnEditAction(row -> handleEditStaff(row));
        view.setOnDeleteAction(row -> handleDeleteStaff(row));

        showStaff();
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

    // Fills the table with the staff members that match the search text
    // reads the current text from the searchField and shows only the staff that match the keyword
    private void showStaff() {
        String keyword = view.getSearchField().getText();
        ArrayList<String> rows = new ArrayList<>();

        for (ClinicStaff member : repository.searchStaff(keyword)) {
            String dateOfBirth = "—";
            if (member.getDateOfBirth() != null) {
                dateOfBirth = member.getDateOfBirth().toString();
            }

            String hireDate = "—";
            if (member.getHiredate() != null) {
                hireDate = member.getHiredate().toString();
            }

            String row = member.getPersonID()
                    + " | " + member.getFullName()
                    + " | " + show(member.getSex())
                    + " | " + dateOfBirth
                    + " | " + show(member.getContactNumber())
                    + " | " + show(member.getEmail())
                    + " | " + member.getRole()
                    + " | " + hireDate;

            rows.add(row);
        }

        view.getStaffTable().getItems().setAll(rows);
    }

    // The first piece of a table row is the staff member's ID
    private ClinicStaff findStaffByRow(String row) {
        int staffID = Integer.parseInt(row.split(" \\| ")[0].trim());
        return repository.findStaffById(staffID);
    }

    private void handleAddStaff() {
        StaffDialog dialog = new StaffDialog();

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            try {
                // The ID is 0 for now. MySQL gives the real one when the staff member is saved.
                ClinicStaff member = new ClinicStaff(
                        0,
                        dialog.getFirstNameField().getText(),
                        dialog.getMiddleNameField().getText(),
                        dialog.getLastNameField().getText(),
                        dialog.getContactNumberField().getText(),
                        dialog.getEmailField().getText(),
                        dialog.getDateOfBirthPicker().getValue(),
                        dialog.getSexBox().getValue(),
                        dialog.getHireDatePicker().getValue(),
                        dialog.getRoleField().getText());

                int generatedID = staffDAO.insert(member);

                if (generatedID > 0) {
                    // The same staff member again, now with the ID from MySQL
                    ClinicStaff saved = new ClinicStaff(
                            generatedID,
                            member.getFirstName(),
                            member.getMiddleName(),
                            member.getLastName(),
                            member.getContactNumber(),
                            member.getEmail(),
                            member.getDateOfBirth(),
                            member.getSex(),
                            member.getHiredate(),
                            member.getRole());

                    repository.addStaff(saved);
                    showStaff();
                    showAlert(Alert.AlertType.INFORMATION, "Staff member saved successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Unable to save the staff member.");
                }

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Unable to save the staff member.");
            }
        });
    }

    private void handleEditStaff(String row) {
        ClinicStaff member = null;

        try {
            member = findStaffByRow(row);
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

        if (member == null) {
            showAlert(Alert.AlertType.ERROR, "The selected staff member could not be found.");
            return;
        }

        // The dialog starts with the staff member's current information
        StaffDialog dialog = new StaffDialog();
        dialog.populateFields(member);

        // The lambda below needs a variable that does not change
        ClinicStaff selected = member;

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            try {
                // Build the changed staff member first. The ClinicStaff class checks every value.
                ClinicStaff updated = new ClinicStaff(
                        selected.getPersonID(),
                        dialog.getFirstNameField().getText(),
                        dialog.getMiddleNameField().getText(),
                        dialog.getLastNameField().getText(),
                        dialog.getContactNumberField().getText(),
                        dialog.getEmailField().getText(),
                        dialog.getDateOfBirthPicker().getValue(),
                        dialog.getSexBox().getValue(),
                        dialog.getHireDatePicker().getValue(),
                        dialog.getRoleField().getText());

                if (staffDAO.update(updated)) {
                    // Saved in MySQL, so change the staff member in the repository too.
                    // The same object is kept because appointments point to it.
                    selected.setFirstName(updated.getFirstName());
                    selected.setMiddleName(updated.getMiddleName());
                    selected.setLastName(updated.getLastName());
                    selected.setContactNumber(updated.getContactNumber());
                    selected.setEmail(updated.getEmail());
                    selected.setDateOfBirth(updated.getDateOfBirth());
                    selected.setSex(updated.getSex());
                    selected.setHiredate(updated.getHiredate());
                    selected.setRole(updated.getRole());

                    showStaff();
                    showAlert(Alert.AlertType.INFORMATION, "Staff member updated successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Unable to update the staff member.");
                }

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Unable to update the staff member.");
            }
        });
    }

    private void handleDeleteStaff(String row) {
        try {
            ClinicStaff member = findStaffByRow(row);

            if (member == null) {
                showAlert(Alert.AlertType.ERROR, "The selected staff member could not be found.");
                return;
            }

            // Referential integrity: a staff member used by appointments cannot be deleted
            int links = repository.countLinks(member);

            if (links > 0) {
                showAlert(Alert.AlertType.WARNING,
                        "This staff member cannot be deleted because " + links
                                + " appointment entries still use them.");
                return;
            }

            // Delete in MySQL first, then in the repository
            if (staffDAO.delete(member.getPersonID())) {
                repository.removeStaff(member);
                showStaff();
                showAlert(Alert.AlertType.INFORMATION, "Staff member archived successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "The staff member could not be deleted.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid staff ID.");

        } catch (SQLException e) {
            e.printStackTrace();
            // Archived appointments are hidden but still in MySQL, so they can still block the delete
            showAlert(Alert.AlertType.ERROR, "Unable to delete the staff member. Archived appointments may still use this staff member.");

        } catch (IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, e.getMessage());
        }
    }
}