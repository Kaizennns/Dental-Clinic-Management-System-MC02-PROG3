package dentalclinic.database;
import dentalclinic.model.enums.InvoiceStatus;
import dentalclinic.model.enums.PaymentStatus;
import dentalclinic.model.transactions.Invoice;
import dentalclinic.model.transactions.Payment;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class PaymentDAO {

    // Plain insert with NO business rules. Prefer recordPayment() from the UI.
    public int insert(Payment payment) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO payment (" +
                "invoiceID, paymentDate, amount, paymentMethod, paymentStatus, referenceNumber" +
                ") VALUES (?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, payment.getInvoice().getTransactionID());

            LocalDate payDate = (payment.getTransactionDate() != null)
                    ? payment.getTransactionDate()
                    : LocalDate.now();
            psmt.setDate(2, java.sql.Date.valueOf(payDate));

            psmt.setDouble(3, payment.getAmount());
            psmt.setString(4, payment.getPaymentMethod());
            psmt.setString(5, payment.getPaymentStatus().name());
            psmt.setString(6, payment.getReferenceNumber());

            // executeUpdate() checks if the INSERT was successful
            // Returns the number of rows affected
            if (psmt.executeUpdate() > 0) {
                resultSet = psmt.getGeneratedKeys(); // Asks MySQL for the auto-generated ID of the row
                if (resultSet.next()) { // Moves to the first row of that result
                    generatedID = resultSet.getInt(1); // Reads column 1 which holds the new ID
                }
            }
        } finally {
            // Closes our database resources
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

    // Total of all COMPLETED payments for one invoice
    public double getTotalPaidForInvoice(int invoiceID) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payment " +
                "WHERE invoiceID = ? AND paymentStatus = 'COMPLETED';";

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(sql)) {
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, invoiceID);
            // Runs the SELECT and goes through the rows it gives back
            try (ResultSet resultSet = psmt.executeQuery()) {
                return resultSet.next() ? resultSet.getDouble(1) : 0.0;
            }
        }
    }

    // Business rules + save, all in ONE transaction:
    //   1. the invoice must not be cancelled
    //   2. a COMPLETED payment cannot exceed the remaining balance
    //   3. the payment is saved
    //   4. the invoice status becomes PAID or PARTIALLY_PAID
    // The invoice row is locked (FOR UPDATE) so two payments cannot overpay at the same time.
    // Throws IllegalArgumentException with a user-friendly message when a rule is broken.
    // Returns the new paymentID.
    public int recordPayment(Payment payment) throws SQLException {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }

        Invoice invoice = payment.getInvoice();

        String lockSql = "SELECT totalAmount, invoiceStatus FROM invoice WHERE invoiceID = ? FOR UPDATE;";
        String paidSql = "SELECT COALESCE(SUM(amount), 0) FROM payment " +
                "WHERE invoiceID = ? AND paymentStatus = 'COMPLETED';";
        String insertSql = "INSERT INTO payment (" +
                "invoiceID, paymentDate, amount, paymentMethod, paymentStatus, referenceNumber" +
                ") VALUES (?, ?, ?, ?, ?, ?);";
        String statusSql = "UPDATE invoice SET invoiceStatus = ? WHERE invoiceID = ?;";

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);   // start the transaction
            try {
                double total;
                InvoiceStatus currentStatus;
                double alreadyPaid;

                try (PreparedStatement psmt = connection.prepareStatement(lockSql)) {
                    // Sets the (?) mark in the query to the value we are searching for
                    psmt.setInt(1, invoice.getTransactionID());
                    // Runs the SELECT and goes through the rows it gives back
                    try (ResultSet resultSet = psmt.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new IllegalArgumentException("That invoice no longer exists.");
                        }
                        total = resultSet.getDouble("totalAmount");
                        currentStatus = InvoiceStatus.fromDb(resultSet.getString("invoiceStatus"));
                    }
                }

                if (currentStatus == InvoiceStatus.CANCELLED) {
                    throw new IllegalArgumentException("Cannot record a payment for a cancelled invoice.");
                }

                try (PreparedStatement psmt = connection.prepareStatement(paidSql)) {
                    psmt.setInt(1, invoice.getTransactionID());
                    // Runs the SELECT and goes through the rows it gives back
                    try (ResultSet resultSet = psmt.executeQuery()) {
                        alreadyPaid = resultSet.next() ? resultSet.getDouble(1) : 0.0;
                    }
                }

                boolean countsAsPaid = payment.getPaymentStatus() == PaymentStatus.COMPLETED;
                double balance = Math.max(0, total - alreadyPaid);

                if (countsAsPaid && payment.getAmount() > balance + 0.005) {
                    throw new IllegalArgumentException(String.format(
                            "Payment of \u20B1%.2f is more than the remaining balance of \u20B1%.2f.",
                            payment.getAmount(), balance));
                }

                int generatedID = -1;
                // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
                try (PreparedStatement psmt = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    psmt.setInt(1, invoice.getTransactionID());
                    LocalDate payDate = (payment.getTransactionDate() != null)
                            ? payment.getTransactionDate()
                            : LocalDate.now();
                    psmt.setDate(2, java.sql.Date.valueOf(payDate));
                    psmt.setDouble(3, payment.getAmount());
                    psmt.setString(4, payment.getPaymentMethod());
                    psmt.setString(5, payment.getPaymentStatus().name());
                    psmt.setString(6, payment.getReferenceNumber());
                    // executeUpdate() runs the query that changes the data in the table
                    psmt.executeUpdate();

                    try (ResultSet keys = psmt.getGeneratedKeys()) {
                        if (keys.next()) {
                            generatedID = keys.getInt(1);
                        }
                    }
                }

                InvoiceStatus newStatus = currentStatus;
                if (countsAsPaid) {
                    double newTotalPaid = alreadyPaid + payment.getAmount();
                    newStatus = (newTotalPaid >= total - 0.005)
                            ? InvoiceStatus.PAID
                            : InvoiceStatus.PARTIALLY_PAID;

                    try (PreparedStatement psmt = connection.prepareStatement(statusSql)) {
                        psmt.setString(1, newStatus.name());
                        psmt.setInt(2, invoice.getTransactionID());
                        psmt.executeUpdate();
                    }
                }

                connection.commit();           // everything succeeded

                // Keep the in-memory invoice in sync with the database
                invoice.setInvoiceStatus(newStatus);
                return generatedID;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();         // undo everything
                throw exception;
            }
        }
    }

    // Loads every payment that was made for one invoice, newest first
    public ArrayList<Payment> getPaymentsByInvoice(Invoice invoice) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        // Holds every row we load
        ArrayList<Payment> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM payment WHERE invoiceID = ? ORDER BY paymentDate DESC, paymentID DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, invoice.getTransactionID());
            // executeQuery() runs the SELECT and gives back the rows it found
            resultSet = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (resultSet.next()) {
                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date payDateSql = resultSet.getDate("paymentDate");
                LocalDate payDate = (payDateSql != null) ? payDateSql.toLocalDate() : LocalDate.now();

                // Builds the Payment object from the columns of the current row
                Payment payment = new Payment(
                        resultSet.getInt("paymentID"),
                        invoice,
                        payDate,
                        resultSet.getDouble("amount"),
                        resultSet.getString("paymentMethod"),
                        PaymentStatus.fromDb(resultSet.getString("paymentStatus")),
                        resultSet.getString("referenceNumber")
                );
                // Changes the database row into an object and adds it to our ArrayList
                list.add(payment);
            }
        } finally {
            // Closes our database resources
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
        return list;
    }

    // Changes the date, amount, method, status and reference number of one payment
    public boolean update(Payment payment) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE payment SET " +
                "paymentDate = ?, amount = ?, paymentMethod = ?, paymentStatus = ?, referenceNumber = ? " +
                "WHERE paymentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            LocalDate payDate = (payment.getTransactionDate() != null)
                    ? payment.getTransactionDate()
                    : LocalDate.now();
            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setDate(1, java.sql.Date.valueOf(payDate));

            psmt.setDouble(2, payment.getAmount());
            psmt.setString(3, payment.getPaymentMethod());
            psmt.setString(4, payment.getPaymentStatus().name());
            psmt.setString(5, payment.getReferenceNumber());
            psmt.setInt(6, payment.getTransactionID());

            return psmt.executeUpdate() > 0; // Returns true if at least one row was affected
        } finally {
            // Closes our database resources
            if (psmt != null) {
                psmt.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
    }

    // Deletes one payment from the payment table using its ID
    // Returns true if a row was removed
    public boolean delete(int paymentID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "DELETE FROM payment WHERE paymentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, paymentID);
            return psmt.executeUpdate() > 0; // Returns true if at least one row was affected
        } finally {
            // Closes our database resources
            if (psmt != null) {
                psmt.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
    }
}