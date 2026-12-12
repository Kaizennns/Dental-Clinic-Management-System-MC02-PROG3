package dentalclinic.database;

import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.VisitType;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DentalRecordDAO {

    // Saves a new dental record as a row in the dentalrecord table
    // Returns the ID that MySQL generated, or -1 if no ID came back
    public int insert(DentalRecord record) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO dentalrecord (" +
                "patientID, dentistID, recordDate, bloodPressure, visitType, clinicalNotes" +
                ") VALUES (?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, record.getPatient().getPersonID());
            psmt.setInt(2, record.getDentist().getPersonID());

            LocalDate date = (record.getRecordDate() != null) ? record.getRecordDate() : LocalDate.now();
            psmt.setDate(3, java.sql.Date.valueOf(date));

            psmt.setString(4, record.getBloodPressure());
            psmt.setString(5, record.getVisitType().name());
            psmt.setString(6, record.getClinicalNotes());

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

    // Loads every dental record together with its patient and dentist (joined from their tables)
    // and returns them as an ArrayList of DentalRecord objects, newest first
    public ArrayList<DentalRecord> getAllDentalRecords() throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        // Holds every row we load
        ArrayList<DentalRecord> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT r.*, " +
                "p.first_name AS p_first, p.middle_name AS p_mid, p.last_name AS p_last, " +
                "p.contact_number AS p_contact, p.email AS p_email, p.dateOfBirth AS p_dob, p.sex AS p_sex, " +
                "p.address, p.city, p.province, p.zip_code, p.occupation, p.bloodType, " +
                "p.emergencyContactName, p.emergencyContactNumber, " +
                "d.first_name AS d_first, d.middle_name AS d_mid, d.last_name AS d_last, " +
                "d.contact_number AS d_contact, d.email AS d_email, d.dateOfBirth AS d_dob, d.sex AS d_sex, " +
                "d.licenseNumber, d.specialization " +
                "FROM dentalrecord r " +
                "JOIN patient p ON r.patientID = p.patientID " +
                "JOIN dentist d ON r.dentistID = d.dentistID " +
                "WHERE r.isArchived = FALSE " +
                "ORDER BY r.recordDate DESC, r.recordID DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // executeQuery() runs the SELECT and gives back the rows it found
            rs = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (rs.next()) {
                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date pDobSql = rs.getDate("p_dob");
                LocalDate pDob = (pDobSql != null) ? pDobSql.toLocalDate() : null;

                // Builds the Patient object from the columns of the current row
                Patient patient = new Patient(
                        rs.getInt("patientID"),
                        rs.getString("p_first"),
                        rs.getString("p_mid"),
                        rs.getString("p_last"),
                        rs.getString("p_contact"),
                        rs.getString("p_email"),
                        pDob,
                        rs.getString("p_sex"),
                        rs.getString("address"),
                        rs.getString("city"),
                        rs.getString("province"),
                        rs.getString("zip_code"),
                        rs.getString("occupation"),
                        rs.getString("bloodType"),
                        rs.getString("emergencyContactName"),
                        rs.getString("emergencyContactNumber")
                );

                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date dDobSql = rs.getDate("d_dob");
                LocalDate dDob = (dDobSql != null) ? dDobSql.toLocalDate() : null;

                // Builds the Dentist object from the columns of the current row
                Dentist dentist = new Dentist(
                        rs.getInt("dentistID"),
                        rs.getString("d_first"),
                        rs.getString("d_mid"),
                        rs.getString("d_last"),
                        rs.getString("d_contact"),
                        rs.getString("d_email"),
                        dDob,
                        rs.getString("d_sex"),
                        rs.getString("licenseNumber"),
                        rs.getString("specialization")
                );

                // Builds the DentalRecord object from the columns of the current row
                DentalRecord record = new DentalRecord(
                        rs.getInt("recordID"),
                        patient,
                        dentist,
                        rs.getString("bloodPressure"),
                        VisitType.valueOf(rs.getString("visitType").toUpperCase()),
                        rs.getString("clinicalNotes")
                );

                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date recDateSql = rs.getDate("recordDate");
                if (recDateSql != null) {
                    record.setRecordDate(recDateSql.toLocalDate());
                }

                // Changes the database row into an object and adds it to our ArrayList
                list.add(record);
            }
        } finally {
            // Closes our database resources
            if (rs != null) rs.close();
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
        return list;
    }

    // Changes the dentist, blood pressure, visit type and notes of one dental record
    // (the patient and the record date stay the same)
    public boolean update(DentalRecord record) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE dentalrecord SET " +
                "dentistID = ?, bloodPressure = ?, visitType = ?, clinicalNotes = ? " +
                "WHERE recordID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setInt(1, record.getDentist().getPersonID());
            psmt.setString(2, record.getBloodPressure());
            psmt.setString(3, record.getVisitType().name());
            psmt.setString(4, record.getClinicalNotes());
            psmt.setInt(5, record.getRecordID());

            return psmt.executeUpdate() > 0; // Returns true if at least one row was affected
        } finally {
            // Closes our database resources
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }

    // Deletes one dental record from the dentalrecord table using its ID
    // Returns true if a row was removed
    public boolean delete(int recordID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "UPDATE dentalrecord SET isArchived = TRUE WHERE recordID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, recordID);
            return psmt.executeUpdate() > 0; // Returns true if at least one row was affected
        } finally {
            // Closes our database resources
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }
}