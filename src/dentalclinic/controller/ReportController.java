package dentalclinic.controller;

import dentalclinic.database.ReportDAO;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.ReportsView;
import dentalclinic.view.UiStyle;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

// Connects the Reports screen to the database
// Reports only read data, so the repository is not changed and no listener is needed
public class ReportController {

    // Names of the reports in the dropdown
    private static final String MONTHLY_REVENUE = "Monthly Revenue Summary";
    private static final String DENTIST_LEADERBOARD = "Dentist Revenue Leaderboard";
    private static final String OVERDUE_INVOICES = "Overdue Invoices Alert";

    private final ReportsView view;
    private final ClinicRepository repository;
    private final ReportDAO reportDAO = new ReportDAO();

    public ReportController(ReportsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        // Runs the selected report when the Run Report button is clicked
        view.getRunReportBtn().setOnAction(e -> runReport());

        // Runs the report again when the user picks a different report
        view.getReportBox().valueProperty().addListener((observable, oldValue, newValue) -> runReport());

        // Initially shows the first report
        runReport();
    }

    // Displays an alert message to the user
    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // Formats a number text as pesos, e.g. "1500.0" becomes "₱1,500.00"
    private String convertAndFormatAmount(String amount) {
        return "₱" + String.format("%,.2f", Double.parseDouble(amount));
    }

    // An empty value is shown as a dash in the table
    private String show(String text) {
        if (text == null || text.isEmpty()) {
            return "—";
        }
        return text;
    }

    // Runs the report that is currently selected in the dropdown
    private void runReport() {
        // Gets the value stored in our ComboBox drop down list (String)
        String report = view.getReportBox().getValue();

        // The date only matters for the overdue report, so the picker is disabled for the others
        view.getAsOfPicker().setDisable(!report.equals(OVERDUE_INVOICES));

        try {
            if (report.equals(MONTHLY_REVENUE)) {
                showMonthlyRevenue();
            } else if (report.equals(DENTIST_LEADERBOARD)) {
                showDentistLeaderboard();
            } else if (report.equals(OVERDUE_INVOICES)) {
                showOverdueInvoices();
            }
        } catch (SQLException ex) {
            showAlert(Alert.AlertType.ERROR, "Could not run the report: " + ex.getMessage());
        }
    }

    // REPORT 1: shows how much the clinic collected each month
    private void showMonthlyRevenue() throws SQLException {
        view.getPurposeLabel().setText("How much money did the clinic collect each month? "
                + "Only completed payments are counted.");
        view.setColumns("Month", "Payments Received", "Total Collected", "Average Payment", "Largest Payment");

        ArrayList<String> rows = new ArrayList<>();
        double grandTotal = 0;

        // Loops through the rows returned by the DAO
        for (String[] r : reportDAO.getMonthlyRevenue()) {
            // r = year, month, payments received, total, average, largest
            String month = r[0] + "-" + String.format("%02d", Integer.parseInt(r[1])); // e.g. 2026-10

            rows.add(month
                    + " | " + r[2]
                    + " | " + convertAndFormatAmount(r[3])
                    + " | " + convertAndFormatAmount(r[4])
                    + " | " + convertAndFormatAmount(r[5]));

            grandTotal += Double.parseDouble(r[3]);
        }

        view.getReportTable().getItems().setAll(rows);
        view.getSummaryLabel().setText("Total collected: " + convertAndFormatAmount(String.valueOf(grandTotal)));
    }

    // REPORT 2: shows every dentist, from the highest billed revenue to the lowest
    private void showDentistLeaderboard() throws SQLException {
        view.getPurposeLabel().setText("Which dentists bring in the most billed revenue? "
                + "Cancelled invoices are not counted.");
        view.setColumns("Rank", "Dentist", "Specialization", "Invoices Issued", "Revenue Billed");

        ArrayList<String> rows = new ArrayList<>();
        double grandTotal = 0;
        int rank = 1;

        for (String[] r : reportDAO.getDentistLeaderboard()) {
            // r = first name, last name, specialization, invoices issued, revenue
            rows.add(rank
                    + " | " + UiStyle.dentistName(r[0], r[1])
                    + " | " + show(r[2])
                    + " | " + r[3]
                    + " | " + convertAndFormatAmount(r[4]));

            grandTotal += Double.parseDouble(r[4]);
            rank++;
        }

        view.getReportTable().getItems().setAll(rows);
        view.getSummaryLabel().setText("Total billed: " + convertAndFormatAmount(String.valueOf(grandTotal)));
    }

    // REPORT 3: shows the unpaid invoices that are already past their due date
    private void showOverdueInvoices() throws SQLException {
        view.getPurposeLabel().setText("Which patients still owe money, how much, and how many days late? "
                + "Shows unpaid invoices that are past their due date as of the chosen date.");
        view.setColumns("Invoice", "Patient", "Due Date", "Days Late", "Total", "Paid", "Balance");

        // Uses today when no date is picked
        LocalDate asOfDate = view.getAsOfPicker().getValue();
        if (asOfDate == null) {
            asOfDate = LocalDate.now();
        }

        ArrayList<String> rows = new ArrayList<>();
        double totalBalance = 0;

        for (String[] r : reportDAO.getOverdueInvoices(asOfDate)) {
            // r = invoice ID, first name, last name, due date, days late, total, paid, balance
            rows.add(r[0]
                    + " | " + UiStyle.personName(r[1], r[2])
                    + " | " + r[3]
                    + " | " + r[4]
                    + " | " + convertAndFormatAmount(r[5])
                    + " | " + convertAndFormatAmount(r[6])
                    + " | " + convertAndFormatAmount(r[7]));

            totalBalance += Double.parseDouble(r[7]);
        }

        view.getReportTable().getItems().setAll(rows);
        view.getSummaryLabel().setText(rows.size() + " overdue invoice(s). Total balance owed: "
                + convertAndFormatAmount(String.valueOf(totalBalance)));
    }
}