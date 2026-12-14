package dentalclinic.database;

import dentalclinic.model.history.PatientPastSurgery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class PatientPastSurgeryDAO {

    // Saves one surgery under the given medical history and returns the new
    // patientPastSurgeryID that MySQL generated (-1 if nothing was inserted).
    public int insert(int medicalHistoryID, PatientPastSurgery surgery) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO patientpastsurgeries (" +
                "medicalHistoryID, surgeryName, surgeryDate, hospitalName, notes" +
                ") VALUES (?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, medicalHistoryID);
            psmt.setString(2, surgery.getSurgeryName());
            psmt.setDate(3, java.sql.Date.valueOf(surgery.getSurgeryDate()));
            psmt.setString(4, surgery.getHospitalName());
            psmt.setString(5, surgery.getNotes());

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

    // Loads every past surgery that belongs to one medical history
    public ArrayList<PatientPastSurgery> getSurgeriesByMedicalHistoryId(int medicalHistoryID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        // Holds every row we load
        ArrayList<PatientPastSurgery> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM patientpastsurgeries WHERE medicalHistoryID = ? AND isArchived = FALSE ORDER BY surgeryDate DESC;";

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
                list.add(new PatientPastSurgery(
                        rs.getInt("patientPastSurgeryID"),
                        rs.getString("surgeryName"),
                        rs.getDate("surgeryDate").toLocalDate(),
                        rs.getString("hospitalName"),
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

    // Saves the edited surgery and returns true if a row was changed
    public boolean update(PatientPastSurgery surgery) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE patientpastsurgeries SET " +
                "surgeryName = ?, surgeryDate = ?, hospitalName = ?, notes = ? " +
                "WHERE patientPastSurgeryID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setString(1, surgery.getSurgeryName());
            psmt.setDate(2, java.sql.Date.valueOf(surgery.getSurgeryDate()));
            psmt.setString(3, surgery.getHospitalName());
            psmt.setString(4, surgery.getNotes());
            psmt.setInt(5, surgery.getSurgeryID());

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

    // Deletes one surgery and returns true if a row was removed
    public boolean delete(int patientPastSurgeryID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "UPDATE patientpastsurgeries SET isArchived = TRUE WHERE patientPastSurgeryID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, patientPastSurgeryID);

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