package dentalclinic.database;

import dentalclinic.model.enums.Severity;
import dentalclinic.model.history.MedicalCondition;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;

public class MedicalConditionDAO {

    // Saves one condition under the given medical history and returns the new
    // medicalConditionID that MySQL generated (-1 if nothing was inserted).
    public int insert(int medicalHistoryID, MedicalCondition condition) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO medicalcondition (" +
                "medicalHistoryID, conditionName, diagnosisDate, severity, notes" +
                ") VALUES (?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, medicalHistoryID);
            psmt.setString(2, condition.getConditionName());

            // diagnosisDate and severity are allowed to be empty
            if (condition.getDiagnosisDate() != null) {
                psmt.setDate(3, java.sql.Date.valueOf(condition.getDiagnosisDate()));
            } else {
                psmt.setNull(3, Types.DATE); // no value, so MySQL stores NULL
            }

            if (condition.getSeverity() != null) {
                psmt.setString(4, condition.getSeverity().name());
            } else {
                psmt.setNull(4, Types.VARCHAR); // no value, so MySQL stores NULL
            }

            psmt.setString(5, condition.getNotes());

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

    // Loads every condition that belongs to one medical history
    public ArrayList<MedicalCondition> getConditionsByMedicalHistoryId(int medicalHistoryID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        // Holds every row we load
        ArrayList<MedicalCondition> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM medicalcondition WHERE medicalHistoryID = ? AND isArchived = FALSE ORDER BY conditionName;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, medicalHistoryID);
            // executeQuery() runs the SELECT and gives back the rows it found
            rs = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (rs.next()) {
                java.sql.Date sqlDate = rs.getDate("diagnosisDate");
                String severityStr = rs.getString("severity");

                // Changes the database row into an object and adds it to our ArrayList
                list.add(new MedicalCondition(
                        rs.getInt("medicalConditionID"),
                        rs.getString("conditionName"),
                        sqlDate != null ? sqlDate.toLocalDate() : null,
                        severityStr != null ? Severity.valueOf(severityStr.toUpperCase()) : null,
                        rs.getString("notes")
                ));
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

    // Saves the edited condition and returns true if a row was changed
    public boolean update(MedicalCondition condition) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE medicalcondition SET " +
                "conditionName = ?, diagnosisDate = ?, severity = ?, notes = ? " +
                "WHERE medicalConditionID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setString(1, condition.getConditionName());

            if (condition.getDiagnosisDate() != null) {
                psmt.setDate(2, java.sql.Date.valueOf(condition.getDiagnosisDate()));
            } else {
                psmt.setNull(2, Types.DATE); // no value, so MySQL stores NULL
            }

            if (condition.getSeverity() != null) {
                psmt.setString(3, condition.getSeverity().name());
            } else {
                psmt.setNull(3, Types.VARCHAR); // no value, so MySQL stores NULL
            }

            psmt.setString(4, condition.getNotes());
            psmt.setInt(5, condition.getMedicalConditionID());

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

    // Deletes one condition and returns true if a row was removed.
    public boolean delete(int medicalConditionID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "UPDATE medicalcondition SET isArchived = TRUE WHERE medicalConditionID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, medicalConditionID);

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