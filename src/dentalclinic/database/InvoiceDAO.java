package dentalclinic.database;

import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.InvoiceStatus;
import dentalclinic.model.enums.VisitType;
import dentalclinic.model.transactions.Invoice;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class InvoiceDAO {

    // Saves a new invoice as a row in the invoice table
    // Returns the ID that MySQL generated, or -1 if no ID came back
    public int insert(Invoice invoice) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO invoice (" +
                "patientID, recordID, invoiceDate, subtotal, discountPercentage, " +
                "discountAmount, totalAmount, invoiceStatus, dueDate" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, invoice.getPatient().getPersonID());
            psmt.setInt(2, invoice.getDentalRecord().getRecordID());

            LocalDate invDate = (invoice.getTransactionDate() != null)
                    ? invoice.getTransactionDate()
                    : LocalDate.now();
            psmt.setDate(3, java.sql.Date.valueOf(invDate));

            psmt.setDouble(4, invoice.getSubtotal());
            psmt.setDouble(5, invoice.getDiscountPercentage());
            psmt.setDouble(6, invoice.getDiscountAmount());
            psmt.setDouble(7, invoice.getTotalAmount());
            psmt.setString(8, invoice.getInvoiceStatus().name());

            if (invoice.getDueDate() != null) {
                psmt.setDate(9, java.sql.Date.valueOf(invoice.getDueDate()));
            } else {
                psmt.setNull(9, java.sql.Types.DATE); // no value, so MySQL stores NULL
            }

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
            if (resultSet != null) resultSet.close();
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
        return generatedID;
    }

    // Loads every invoice together with its patient, dental record and dentist (joined from their tables)
    // and returns them as an ArrayList of Invoice objects, newest first
    public ArrayList<Invoice> getAllInvoices() throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        // Holds every row we load
        ArrayList<Invoice> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT i.*, " +
                "p.first_name AS p_first, p.middle_name AS p_mid, p.last_name AS p_last, " +
                "p.sex AS p_sex, p.contact_number AS p_contact, p.email AS p_email, " +
                "p.dateOfBirth AS p_dob, p.occupation AS p_occ, p.address AS p_addr, " +
                "p.city AS p_city, p.province AS p_prov, p.zip_code AS p_zip, " +
                "p.bloodType AS p_blood, p.emergencyContactName AS p_ec_name, " +
                "p.emergencyContactNumber AS p_ec_num, " +
                "r.bloodPressure, r.visitType, r.clinicalNotes, " +
                "d.dentistID, d.first_name AS d_first, d.middle_name AS d_mid, d.last_name AS d_last, " +
                "d.contact_number AS d_contact, d.email AS d_email, d.dateOfBirth AS d_dob, d.sex AS d_sex, " +
                "d.licenseNumber, d.specialization " +
                "FROM invoice i " +
                "JOIN patient p ON i.patientID = p.patientID " +
                "JOIN dentalrecord r ON i.recordID = r.recordID " +
                "JOIN dentist d ON r.dentistID = d.dentistID " +
                "WHERE i.isArchived = FALSE " +
                "ORDER BY i.invoiceDate DESC, i.invoiceID DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // executeQuery() runs the SELECT and gives back the rows it found
            resultSet = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (resultSet.next()) {
                java.sql.Date pDobSql = resultSet.getDate("p_dob");
                // Builds the Patient object from the columns of the current row
                Patient patient = new Patient(
                        resultSet.getInt("patientID"),
                        resultSet.getString("p_first"),
                        resultSet.getString("p_mid"),
                        resultSet.getString("p_last"),
                        resultSet.getString("p_contact"),
                        resultSet.getString("p_email"),
                        (pDobSql != null) ? pDobSql.toLocalDate() : null,
                        resultSet.getString("p_sex"),
                        resultSet.getString("p_addr"),
                        resultSet.getString("p_city"),
                        resultSet.getString("p_prov"),
                        resultSet.getString("p_zip"),
                        resultSet.getString("p_occ"),
                        resultSet.getString("p_blood"),
                        resultSet.getString("p_ec_name"),
                        resultSet.getString("p_ec_num")
                );

                java.sql.Date dDobSql = resultSet.getDate("d_dob");
                // Builds the Dentist object from the columns of the current row
                Dentist dentist = new Dentist(
                        resultSet.getInt("dentistID"),
                        resultSet.getString("d_first"),
                        resultSet.getString("d_mid"),
                        resultSet.getString("d_last"),
                        resultSet.getString("d_contact"),
                        resultSet.getString("d_email"),
                        (dDobSql != null) ? dDobSql.toLocalDate() : null,
                        resultSet.getString("d_sex"),
                        resultSet.getString("licenseNumber"),
                        resultSet.getString("specialization")
                );

                // Builds the DentalRecord object from the columns of the current row
                DentalRecord record = new DentalRecord(
                        resultSet.getInt("recordID"),
                        patient,
                        dentist,
                        resultSet.getString("bloodPressure"),
                        VisitType.valueOf(resultSet.getString("visitType").toUpperCase()),
                        resultSet.getString("clinicalNotes")
                );

                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date dueSql = resultSet.getDate("dueDate");
                LocalDate dueDate = (dueSql != null) ? dueSql.toLocalDate() : null;

                // Builds the Invoice object from the columns of the current row
                Invoice invoice = new Invoice(
                        resultSet.getInt("invoiceID"),
                        patient,
                        record,
                        resultSet.getDate("invoiceDate").toLocalDate(),
                        resultSet.getDouble("subtotal"),
                        resultSet.getDouble("discountPercentage"),
                        InvoiceStatus.fromDb(resultSet.getString("invoiceStatus")),
                        dueDate
                );
                // Changes the database row into an object and adds it to our ArrayList
                list.add(invoice);
            }
        } finally {
            // Closes our database resources
            if (resultSet != null) resultSet.close();
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
        return list;
    }

    // Changes the dates, amounts and status of one invoice in the MySQL database
    public boolean update(Invoice invoice) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE invoice SET " +
                "invoiceDate = ?, subtotal = ?, discountPercentage = ?, discountAmount = ?, " +
                "totalAmount = ?, invoiceStatus = ?, dueDate = ? " +
                "WHERE invoiceID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            LocalDate invDate = (invoice.getTransactionDate() != null)
                    ? invoice.getTransactionDate()
                    : LocalDate.now();
            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setDate(1, java.sql.Date.valueOf(invDate));
            psmt.setDouble(2, invoice.getSubtotal());
            psmt.setDouble(3, invoice.getDiscountPercentage());
            psmt.setDouble(4, invoice.getDiscountAmount());
            psmt.setDouble(5, invoice.getTotalAmount());
            psmt.setString(6, invoice.getInvoiceStatus().name());

            if (invoice.getDueDate() != null) {
                psmt.setDate(7, java.sql.Date.valueOf(invoice.getDueDate()));
            } else {
                psmt.setNull(7, java.sql.Types.DATE); // no value, so MySQL stores NULL
            }

            psmt.setInt(8, invoice.getTransactionID());

            return psmt.executeUpdate() > 0; // Returns true if at least one row was affected
        } finally {
            // Closes our database resources
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }

    // Deletes one invoice from the invoice table using its ID
    // Returns true if a row was removed
    public boolean delete(int invoiceID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "UPDATE invoice SET isArchived = TRUE WHERE invoiceID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, invoiceID);
            return psmt.executeUpdate() > 0; // Returns true if at least one row was affected
        } finally {
            // Closes our database resources
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }
}