package dentalclinic.database;
import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.transactions.Invoice;
import dentalclinic.model.transactions.Payment;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class PaymentDAO {

    public int insert(Payment payment) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        String query = "INSERT INTO payment (" +
                "invoiceID, paymentDate, amount, paymentMethod, paymentStatus, referenceNumber" +
                ") VALUES (?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setInt(1, payment.getInvoice().getTransactionID());

            LocalDate payDate = (payment.getTransactionDate() != null)
                    ? payment.getTransactionDate()
                    : LocalDate.now();
            psmt.setDate(2, java.sql.Date.valueOf(payDate));

            psmt.setDouble(3, payment.getAmount());
            psmt.setString(4, payment.getPaymentMethod());
            psmt.setString(5, payment.getPaymentStatus());
            psmt.setString(6, payment.getReferenceNumber());

            if (psmt.executeUpdate() > 0) {
                resultSet = psmt.getGeneratedKeys();
                if (resultSet.next()) {
                    generatedID = resultSet.getInt(1);
                }
            }
        } finally {
            if (resultSet != null) {
                resultSet.close();
            }
            if (psmt != null) {
                psmt.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
        return generatedID;
    }

    public ArrayList<Payment> getPaymentsByInvoice(Invoice invoice) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<Payment> list = new ArrayList<>();

        String query = "SELECT * FROM payment WHERE invoiceID = ? ORDER BY paymentDate DESC, paymentID DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, invoice.getTransactionID());
            rs = psmt.executeQuery();

            while (rs.next()) {
                java.sql.Date payDateSql = rs.getDate("paymentDate");
                LocalDate payDate = (payDateSql != null) ? payDateSql.toLocalDate() : LocalDate.now();

                Payment payment = new Payment(
                        rs.getInt("paymentID"),
                        invoice,
                        payDate,
                        rs.getDouble("amount"),
                        rs.getString("paymentMethod"),
                        rs.getString("paymentStatus"),
                        rs.getString("referenceNumber")
                );
                list.add(payment);
            }
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (psmt != null) {
                psmt.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
        return list;
    }

    public boolean update(Payment payment) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE payment SET " +
                "paymentDate = ?, amount = ?, paymentMethod = ?, paymentStatus = ?, referenceNumber = ? " +
                "WHERE paymentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            LocalDate payDate = (payment.getTransactionDate() != null)
                    ? payment.getTransactionDate()
                    : LocalDate.now();
            psmt.setDate(1, java.sql.Date.valueOf(payDate));

            psmt.setDouble(2, payment.getAmount());
            psmt.setString(3, payment.getPaymentMethod());
            psmt.setString(4, payment.getPaymentStatus());
            psmt.setString(5, payment.getReferenceNumber());
            psmt.setInt(6, payment.getTransactionID());

            return psmt.executeUpdate() > 0;
        } finally {
            if (psmt != null) {
                psmt.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
    }

    public boolean delete(int paymentID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM payment WHERE paymentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, paymentID);
            return psmt.executeUpdate() > 0;
        } finally {
            if (psmt != null) {
                psmt.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
    }
}