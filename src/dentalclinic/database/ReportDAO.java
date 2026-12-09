package dentalclinic.database;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ReportDAO {

    // REPORT 1: Monthly Revenue Summary
    public ArrayList<String[]> getMonthlyRevenue() throws SQLException {
        ArrayList<String[]> rows = new ArrayList<>();

        String query = "SELECT YEAR(paymentDate) AS pay_year, " +
                "       MONTH(paymentDate) AS pay_month, " +
                "       COUNT(*) AS payments_received, " +
                "       SUM(amount) AS total_collected, " +
                "       AVG(amount) AS average_payment, " +
                "       MAX(amount) AS largest_payment " +
                "FROM payment " +
                "WHERE paymentStatus = 'COMPLETED' " +   // pending and refunded payments are not income
                "GROUP BY YEAR(paymentDate), MONTH(paymentDate) " +
                "ORDER BY pay_year, pay_month;";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query);
             ResultSet resultSet = psmt.executeQuery()) {

            // next() moves to the next row of the result. It returns false when there are no more rows
            while (resultSet.next()) {
                rows.add(new String[]{
                        String.valueOf(resultSet.getInt("pay_year")),
                        String.valueOf(resultSet.getInt("pay_month")),
                        String.valueOf(resultSet.getInt("payments_received")),
                        String.valueOf(resultSet.getDouble("total_collected")),
                        String.valueOf(resultSet.getDouble("average_payment")),
                        String.valueOf(resultSet.getDouble("largest_payment"))
                });
            }
        }
        return rows;
    }

    // REPORT 2: Dentist Revenue Leaderboard
    // LEFT JOIN keeps dentists that have no invoices yet, so every dentist is listed
    public ArrayList<String[]> getDentistLeaderboard() throws SQLException {
        ArrayList<String[]> rows = new ArrayList<>();

        String query = "SELECT d.first_name, d.last_name, d.specialization, " +
                "       COUNT(i.invoiceID) AS invoices_issued, " +
                "       SUM(i.totalAmount) AS revenue_billed " +
                "FROM dentist d " +
                "LEFT JOIN dentalrecord r ON r.dentistID = d.dentistID " +
                "LEFT JOIN invoice i ON i.recordID = r.recordID AND i.invoiceStatus <> 'CANCELLED' " +
                "GROUP BY d.dentistID, d.first_name, d.last_name, d.specialization " +
                "ORDER BY revenue_billed DESC, d.last_name;";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query);
             ResultSet resultSet = psmt.executeQuery()) {

            while (resultSet.next()) {
                rows.add(new String[]{
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("specialization"),
                        String.valueOf(resultSet.getInt("invoices_issued")),
                        // getDouble gives 0.0 when the SUM is NULL (a dentist with no invoices)
                        String.valueOf(resultSet.getDouble("revenue_billed"))
                });
            }
        }
        return rows;
    }

    // REPORT 3: Overdue Invoices Alert
    // Each row: invoice ID, first name, last name, due date, days late, total, paid so far, balance
    // asOfDate is the date used to decide if an invoice is late
    public ArrayList<String[]> getOverdueInvoices(LocalDate asOfDate) throws SQLException {
        ArrayList<String[]> rows = new ArrayList<>();

        // The WITH part totals the completed payments of every invoice
        // The extra 0 row for each invoice makes unpaid invoices total 0 instead of NULL
        // Each ? is filled in below
        String query = "SELECT " +
                        "    i.invoiceID, " +
                        "    p.first_name, " +
                        "    p.last_name, " +
                        "    i.dueDate, " +
                        "    DATEDIFF(?, i.dueDate) AS days_late, " +
                        "    i.totalAmount, " +
                        "    CASE " +
                        "        WHEN SUM(pay.amount) IS NULL THEN 0 " +
                        "        ELSE SUM(pay.amount) " +
                        "    END AS total_paid, " +
                        "    i.totalAmount - " +
                        "    CASE " +
                        "        WHEN SUM(pay.amount) IS NULL THEN 0 " +
                        "        ELSE SUM(pay.amount) " +
                        "    END AS balance " +
                        "FROM invoice i " +
                        "JOIN patient p " +
                        "    ON p.patientID = i.patientID " +
                        "LEFT JOIN payment pay " +
                        "    ON pay.invoiceID = i.invoiceID " +
                        "    AND pay.paymentStatus = 'COMPLETED' " +
                        "WHERE i.invoiceStatus IN ('UNPAID', 'PARTIALLY_PAID') " +
                        "    AND i.dueDate < ? " +
                        "GROUP BY " +
                        "    i.invoiceID, " +
                        "    p.first_name, " +
                        "    p.last_name, " +
                        "    i.dueDate, " +
                        "    i.totalAmount " +
                        "ORDER BY days_late DESC;";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            // The same date is used for both ? marks
            psmt.setDate(1, java.sql.Date.valueOf(asOfDate));
            psmt.setDate(2, java.sql.Date.valueOf(asOfDate));

            try (ResultSet resultSet = psmt.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(new String[]{
                            String.valueOf(resultSet.getInt("invoiceID")),
                            resultSet.getString("first_name"),
                            resultSet.getString("last_name"),
                            resultSet.getDate("dueDate").toString(),
                            String.valueOf(resultSet.getInt("days_late")),
                            String.valueOf(resultSet.getDouble("totalAmount")),
                            String.valueOf(resultSet.getDouble("total_paid")),
                            String.valueOf(resultSet.getDouble("balance"))
                    });
                }
            }
        }
        return rows;
    }
}