package dentalclinic.database;
import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.clinical.DentalDiagnosis;
import dentalclinic.model.enums.DiagnosisStatus;
import dentalclinic.model.enums.Severity;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DentalDiagnosisDAO {

    // Saves a new dental diagnosis as a row in the dentaldiagnosis table
    // Returns the ID that MySQL generated, or -1 if no ID came back
    public int insert(int recordID, DentalDiagnosis diagnosis) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO dentaldiagnosis (" +
                "recordID, conditionName, diagnosisDate, severity, diagnosisStatus, diagnosisNotes" +
                ") VALUES (?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, recordID);
            psmt.setString(2, diagnosis.getConditionName());

            LocalDate date = (diagnosis.getDiagnosisDate() != null)
                    ? diagnosis.getDiagnosisDate()
                    : LocalDate.now();
            psmt.setDate(3, java.sql.Date.valueOf(date));

            psmt.setString(4, diagnosis.getSeverity().name());
            psmt.setString(5, diagnosis.getDiagnosisStatus().name());
            psmt.setString(6, diagnosis.getDiagnosisNotes());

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

    // Loads every diagnosis that belongs to one dental record, newest first
    public ArrayList<DentalDiagnosis> getDiagnosesByRecordId(int recordID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        // Holds every row we load
        ArrayList<DentalDiagnosis> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM dentaldiagnosis WHERE recordID = ? AND isArchived = FALSE ORDER BY diagnosisDate DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, recordID);
            // executeQuery() runs the SELECT and gives back the rows it found
            rs = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (rs.next()) {
                // Builds the DentalDiagnosis object from the columns of the current row
                DentalDiagnosis diagnosis = new DentalDiagnosis(
                        rs.getInt("diagnosisID"),
                        rs.getString("conditionName"),
                        rs.getDate("diagnosisDate").toLocalDate(),
                        Severity.valueOf(rs.getString("severity").toUpperCase()),
                        rs.getString("diagnosisNotes")
                );

                String statusStr = rs.getString("diagnosisStatus");
                if (statusStr != null && !statusStr.isBlank()) {
                    diagnosis.setDiagnosisStatus(DiagnosisStatus.valueOf(statusStr.toUpperCase()));
                }

                // Changes the database row into an object and adds it to our ArrayList
                list.add(diagnosis);
            }
        } finally {
            // Closes our database resources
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

    // Updates an existing dental diagnosis row in MySQL using the information stored in the object
    // Returns true if a row was changed
    public boolean update(DentalDiagnosis diagnosis) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE dentaldiagnosis SET " +
                "conditionName = ?, diagnosisDate = ?, severity = ?, diagnosisStatus = ?, diagnosisNotes = ? " +
                "WHERE diagnosisID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setString(1, diagnosis.getConditionName());
            psmt.setDate(2, java.sql.Date.valueOf(diagnosis.getDiagnosisDate()));
            psmt.setString(3, diagnosis.getSeverity().name());
            psmt.setString(4, diagnosis.getDiagnosisStatus().name());
            psmt.setString(5, diagnosis.getDiagnosisNotes());
            psmt.setInt(6, diagnosis.getDiagnosisID());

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

    // Deletes one dental diagnosis from the dentaldiagnosis table using its ID
    // Returns true if a row was removed
    public boolean delete(int diagnosisID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "UPDATE dentaldiagnosis SET isArchived = TRUE WHERE diagnosisID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, diagnosisID);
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