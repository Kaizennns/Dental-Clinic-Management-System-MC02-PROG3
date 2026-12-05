
package dentalclinic.controller;

import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.StaffView;
import dentalclinic.view.dialog.StaffDialog;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;


// Connects the Clinic Staff screen to the repository and handles staff operations.
public class StaffController {

    private final StaffView view;
    private final ClinicRepository repository;


    // Constructor
    public StaffController(StaffView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        // Refreshes the table whenever the repository's data changes.
        this.repository.addChangeListener(
                () -> handleSearch(view.getSearchField().getText()));

        view.getAddStaffBtn().setOnAction(e -> handleAddStaff());

        view.getSearchField().textProperty().addListener(
                (obs, oldVal, newVal) -> handleSearch(newVal));

        view.setOnEditAction(this::handleEditStaff);
        view.setOnDeleteAction(this::handleDeleteStaff);

        // Displays all staff members when the screen is first opened.
        showStaff(repository.getStaff());
    }

    // Fills the table with the staff members from the provided list.
    private void showStaff(ArrayList<ClinicStaff> staffList) {
        ArrayList<String> staffRows = new ArrayList<>();

        for (ClinicStaff member : staffList) {
            staffRows.add(formatStaffRow(member));
        }

        view.getStaffTable().getItems().setAll(staffRows);
    }

    // Converts a staff member's information into one formatted table row.
    private String formatStaffRow(ClinicStaff member) {
        return member.getPersonID() + " | "
                + member.getFullName() + " | "
                + member.getDateOfBirth() + " | "
                + member.getSex() + " | "
                + member.getRole() + " | "
                + member.getHiredate() + " | "
                + member.getContactNumber() + " | "
                + member.getEmail();
    }

    // Opens the dialog for registering a new clinic staff member.
    private void handleAddStaff() {
        StaffDialog dialog = new StaffDialog();

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            // Gets the information entered in the staff form.
            String firstName = dialog.getFirstNameField().getText();
            String middleName = dialog.getMiddleNameField().getText();
            String lastName = dialog.getLastNameField().getText();
            String contact = dialog.getContactNumberField().getText();
            String email = dialog.getEmailField().getText();
            LocalDate dob = dialog.getDateOfBirthPicker().getValue();
            String sexValue = dialog.getSexBox().getValue();
            String role = dialog.getRoleField().getText();
            LocalDate hireDate = dialog.getHireDatePicker().getValue();

            // Checks whether all required fields have been completed.
            if (firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || role == null || role.isBlank()) {
                new Alert(Alert.AlertType.WARNING,
                        "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                // Creates a staff member with ID 0. The repository handles saving and assigning the actual ID.
                ClinicStaff draft = new ClinicStaff(
                        0,
                        firstName,
                        middleName,
                        lastName,
                        contact,
                        email,
                        dob,
                        sexValue,
                        hireDate,
                        role
                );

                repository.registerStaff(draft);

                new Alert(Alert.AlertType.INFORMATION,
                        "Staff member saved successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();

            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR,
                        "Unable to save the staff member.").showAndWait();
            }
        });
    }

    // Shows only the staff members whose information matches the search text.
    private void handleSearch(String keyword) {
        showStaff(repository.searchStaff(keyword));
    }

    // Opens the dialog for editing an existing staff member.
    private void handleEditStaff(String staffInfo) {
        if (staffInfo == null || staffInfo.isEmpty()) {
            return;
        }

        // The first piece of a table row is the staff member's ID.
        int staffID = Integer.parseInt(staffInfo.split(" \\| ")[0]);
        ClinicStaff selected = repository.findStaffById(staffID);

        if (selected == null) {
            return;
        }

        // The dialog starts with the staff member's current information.
        StaffDialog dialog = new StaffDialog();
        dialog.populateFields(selected);

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            // Gets the updated information entered in the form.
            String firstName = dialog.getFirstNameField().getText();
            String middleName = dialog.getMiddleNameField().getText();
            String lastName = dialog.getLastNameField().getText();
            String contact = dialog.getContactNumberField().getText();
            String email = dialog.getEmailField().getText();
            LocalDate dob = dialog.getDateOfBirthPicker().getValue();
            String sexValue = dialog.getSexBox().getValue();
            String role = dialog.getRoleField().getText();
            LocalDate hireDate = dialog.getHireDatePicker().getValue();

            // Checks whether all required fields have been completed.
            if (firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || role == null || role.isBlank()) {
                new Alert(Alert.AlertType.WARNING,
                        "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                // Creates an updated staff member while keeping the original ID.
                ClinicStaff updated = new ClinicStaff(
                        selected.getPersonID(),
                        firstName,
                        middleName,
                        lastName,
                        contact,
                        email,
                        dob,
                        sexValue,
                        hireDate,
                        role
                );

                // Saves the changes through the repository and updates its stored staff member.
                repository.updateStaff(selected, updated);

                new Alert(Alert.AlertType.INFORMATION,
                        "Staff member updated successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();

            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR,
                        "Unable to update the staff member.").showAndWait();
            }
        });
    }

    // Deletes an existing staff member.
    private void handleDeleteStaff(String staffInfo) {
        if (staffInfo == null || staffInfo.isEmpty()) {
            return;
        }

        try {
            int staffID = Integer.parseInt(staffInfo.split(" \\| ")[0]);
            ClinicStaff selected = repository.findStaffById(staffID);

            if (selected == null) {
                return;
            }

            // The repository checks whether the staff member is still referenced by appointments.
            repository.deleteStaff(selected);

            new Alert(Alert.AlertType.INFORMATION,
                    "Staff member deleted successfully!").showAndWait();

        } catch (IllegalArgumentException | IllegalStateException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "The staff member could not be deleted.").showAndWait();
        }
    }
}
