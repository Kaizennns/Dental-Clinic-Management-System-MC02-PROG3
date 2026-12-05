package dentalclinic.controller;

import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.StaffView;
import dentalclinic.view.dialog.StaffDialog;
import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class StaffController {

    private final StaffView view;
    private final ClinicRepository repository;

    public StaffController(StaffView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        this.repository.addChangeListener(() -> handleSearch(view.getSearchField().getText()));

        view.getAddStaffBtn().setOnAction(e -> handleAddStaff());
        view.getSearchField().textProperty().addListener((obs, oldVal, newVal) -> handleSearch(newVal));
        view.setOnEditAction(this::handleEditStaff);
        view.setOnDeleteAction(this::handleDeleteStaff);

        showStaff(repository.getStaff());
    }

    private void showStaff(ArrayList<ClinicStaff> staffList) {
        ArrayList<String> staffRows = new ArrayList<>();
        for (ClinicStaff member : staffList) {
            staffRows.add(formatStaffRow(member));
        }
        view.getStaffTable().getItems().setAll(staffRows);
    }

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

    private void handleAddStaff() {
        StaffDialog dialog = new StaffDialog();

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            String firstName = dialog.getFirstNameField().getText();
            String middleName = dialog.getMiddleNameField().getText();
            String lastName = dialog.getLastNameField().getText();
            String contact = dialog.getContactNumberField().getText();
            String email = dialog.getEmailField().getText();
            LocalDate dob = dialog.getDateOfBirthPicker().getValue();
            String sexValue = dialog.getSexBox().getValue();
            String role = dialog.getRoleField().getText();
            LocalDate hireDate = dialog.getHireDatePicker().getValue();

            if (firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || role == null || role.isBlank()) {
                new Alert(Alert.AlertType.WARNING, "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                ClinicStaff draft = new ClinicStaff(
                        0, firstName, middleName, lastName,
                        contact, email, dob, sexValue,
                        hireDate, role
                );

                repository.registerStaff(draft);
                new Alert(Alert.AlertType.INFORMATION, "Staff member saved successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Unable to save the staff member.").showAndWait();
            }
        });
    }

    private void handleSearch(String keyword) {
        showStaff(repository.searchStaff(keyword));
    }

    private void handleEditStaff(String staffInfo) {
        if (staffInfo == null || staffInfo.isEmpty()) return;

        int staffID = Integer.parseInt(staffInfo.split(" \\| ")[0]);
        ClinicStaff selected = repository.findStaffById(staffID);
        if (selected == null) return;

        StaffDialog dialog = new StaffDialog();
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
            String role = dialog.getRoleField().getText();
            LocalDate hireDate = dialog.getHireDatePicker().getValue();

            if (firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || role == null || role.isBlank()) {
                new Alert(Alert.AlertType.WARNING, "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                ClinicStaff updated = new ClinicStaff(
                        selected.getPersonID(), firstName, middleName, lastName,
                        contact, email, dob, sexValue,
                        hireDate, role
                );

                repository.updateStaff(selected, updated);
                new Alert(Alert.AlertType.INFORMATION, "Staff member updated successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Unable to update the staff member.").showAndWait();
            }
        });
    }

    private void handleDeleteStaff(String staffInfo) {
        if (staffInfo == null || staffInfo.isEmpty()) return;

        try {
            int staffID = Integer.parseInt(staffInfo.split(" \\| ")[0]);
            ClinicStaff selected = repository.findStaffById(staffID);
            if (selected == null) return;

            repository.deleteStaff(selected);
            new Alert(Alert.AlertType.INFORMATION, "Staff member deleted successfully!").showAndWait();

        } catch (IllegalArgumentException | IllegalStateException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "The staff member could not be deleted.").showAndWait();
        }
    }
}