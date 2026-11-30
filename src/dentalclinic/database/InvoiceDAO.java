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

    public int insert(Invoice invoice) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        String query = "INSERT INTO invoice (" +
                "patientID, recordID, invoiceDate, subtotal, discountPercentage, " +
                "discountAmount, totalAmount, invoiceStatus, dueDate" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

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
                psmt.setNull(9, java.sql.Types.DATE);
            }

            if (psmt.executeUpdate() > 0) {
                resultSet = psmt.getGeneratedKeys();
                if (resultSet.next()) {
                    generatedID = resultSet.getInt(1);
                }
            }
        } finally {
            if (resultSet != null) resultSet.close();
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
        return generatedID;
    }

    public ArrayList<Invoice> getAllInvoices() throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        ArrayList<Invoice> list = new ArrayList<>();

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
                "ORDER BY i.invoiceDate DESC, i.invoiceID DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            resultSet = psmt.executeQuery();

            while (resultSet.next()) {
                java.sql.Date pDobSql = resultSet.getDate("p_dob");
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

                DentalRecord record = new DentalRecord(
                        resultSet.getInt("recordID"),
                        patient,
                        dentist,
                        resultSet.getString("bloodPressure"),
                        VisitType.valueOf(resultSet.getString("visitType").toUpperCase()),
                        resultSet.getString("clinicalNotes")
                );

                java.sql.Date dueSql = resultSet.getDate("dueDate");
                LocalDate dueDate = (dueSql != null) ? dueSql.toLocalDate() : null;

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
                list.add(invoice);
            }
        } finally {
            if (resultSet != null) resultSet.close();
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
        return list;
    }

    public boolean update(Invoice invoice) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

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
            psmt.setDate(1, java.sql.Date.valueOf(invDate));
            psmt.setDouble(2, invoice.getSubtotal());
            psmt.setDouble(3, invoice.getDiscountPercentage());
            psmt.setDouble(4, invoice.getDiscountAmount());
            psmt.setDouble(5, invoice.getTotalAmount());
            psmt.setString(6, invoice.getInvoiceStatus().name());

            if (invoice.getDueDate() != null) {
                psmt.setDate(7, java.sql.Date.valueOf(invoice.getDueDate()));
            } else {
                psmt.setNull(7, java.sql.Types.DATE);
            }

            psmt.setInt(8, invoice.getTransactionID());

            return psmt.executeUpdate() > 0;
        } finally {
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }

    public boolean delete(int invoiceID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM invoice WHERE invoiceID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, invoiceID);
            return psmt.executeUpdate() > 0;
        } finally {
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }
}