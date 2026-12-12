package dentalclinic.database;

import dentalclinic.model.history.Medication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class MedicationDAO {

    // Saves one medication under the given medical history and returns the new
    // medicationID that MySQL generated (-1 if nothing was inserted).
    public int insert(int medicalHistoryID, Medication medication) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO medication (" +
                "medicalHistoryID, medicationName, dosage, frequency, startDate, notes" +
                ") VALUES (?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, medicalHistoryID);
            psmt.setString(2, medication.getMedicationName());
            psmt.setString(3, medication.getDosage());
            psmt.setString(4, medication.getFrequency());
            psmt.setDate(5, java.sql.Date.valueOf(medication.getStartDate()));
            psmt.setString(6, medication.getNotes());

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

    // Loads every medication that belongs to one medical history
    public ArrayList<Medication> getMedicationsByMedicalHistoryId(int medicalHistoryID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        // Holds every row we load
        ArrayList<Medication> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM medication WHERE medicalHistoryID = ? AND isArchived = FALSE ORDER BY startDate DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, medicalHistoryID);
            // executeQuery() runs the SELECT and gives back the rows it found
            rs = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (rs.next()) {
                // Changes the database row into an object and adds it to our ArrayList
                list.add(new Medication(
                        rs.getInt("medicationID"),
                        rs.getString("medicationName"),
                        rs.getString("dosage"),
                        rs.getString("frequency"),
                        rs.getDate("startDate").toLocalDate(),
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

    // Saves the edited medication and returns true if a row was changed
    public boolean update(Medication medication) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE medication SET " +
                "medicationName = ?, dosage = ?, frequency = ?, startDate = ?, notes = ? " +
                "WHERE medicationID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setString(1, medication.getMedicationName());
            psmt.setString(2, medication.getDosage());
            psmt.setString(3, medication.getFrequency());
            psmt.setDate(4, java.sql.Date.valueOf(medication.getStartDate()));
            psmt.setString(5, medication.getNotes());
            psmt.setInt(6, medication.getMedicationID());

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

    // Deletes one medication and returns true if a row was removed
    public boolean delete(int medicationID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "UPDATE medication SET isArchived = TRUE WHERE medicationID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, medicationID);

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