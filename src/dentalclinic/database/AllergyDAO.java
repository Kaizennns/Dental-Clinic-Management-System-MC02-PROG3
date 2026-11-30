package dentalclinic.database;

import dentalclinic.model.enums.Severity;
import dentalclinic.model.history.Allergy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class AllergyDAO {

    // Saves one allergy under the given medical history and returns the new
    // allergyID that MySQL generated (-1 if nothing was inserted).
    public int insert(int medicalHistoryID, Allergy allergy) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        String query = "INSERT INTO allergy (" +
                "medicalHistoryID, allergen, severity, reaction, notes" +
                ") VALUES (?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setInt(1, medicalHistoryID);
            psmt.setString(2, allergy.getAllergen());
            psmt.setString(3, allergy.getSeverity().name());
            psmt.setString(4, allergy.getReaction());
            psmt.setString(5, allergy.getNotes());

            // executeUpdate() returns how many rows were added
            if (psmt.executeUpdate() > 0) {
                resultSet = psmt.getGeneratedKeys(); // Ask MySQL for the auto-generated ID of the row
                if (resultSet.next()) { // Move to the first (and only) row of that result
                    generatedID = resultSet.getInt(1); // Read column 1, which holds the new ID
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

    // Loads every allergy that belongs to one medical history
    public ArrayList<Allergy> getAllergiesByMedicalHistoryId(int medicalHistoryID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<Allergy> list = new ArrayList<>();

        String query = "SELECT * FROM allergy WHERE medicalHistoryID = ? ORDER BY allergen;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, medicalHistoryID);
            rs = psmt.executeQuery();

            // moves to the next row of the query result. It returns true if there is a row and false when the rows run out
            while (rs.next()) {
                list.add(new Allergy(
                        rs.getInt("allergyID"),
                        rs.getString("allergen"),
                        Severity.valueOf(rs.getString("severity").toUpperCase()),
                        rs.getString("reaction"),
                        rs.getString("notes")
                ));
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

    // Saves the  edited allergy and returns true if a row was changed
    public boolean update(Allergy allergy) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE allergy SET " +
                "allergen = ?, severity = ?, reaction = ?, notes = ? " +
                "WHERE allergyID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setString(1, allergy.getAllergen());
            psmt.setString(2, allergy.getSeverity().name());
            psmt.setString(3, allergy.getReaction());
            psmt.setString(4, allergy.getNotes());
            psmt.setInt(5, allergy.getAllergyID());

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

    // Deletes one allergy and returns true if a row was removed
    public boolean delete(int allergyID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM allergy WHERE allergyID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, allergyID);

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