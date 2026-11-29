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

        String query = "INSERT INTO medication (" +
                "medicalHistoryID, medicationName, dosage, frequency, startDate, notes" +
                ") VALUES (?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setInt(1, medicalHistoryID);
            psmt.setString(2, medication.getMedicationName());
            psmt.setString(3, medication.getDosage());
            psmt.setString(4, medication.getFrequency());
            psmt.setDate(5, java.sql.Date.valueOf(medication.getStartDate()));
            psmt.setString(6, medication.getNotes());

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

    // Loads every medication that belongs to one medical history
    public ArrayList<Medication> getMedicationsByMedicalHistoryId(int medicalHistoryID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<Medication> list = new ArrayList<>();

        String query = "SELECT * FROM medication WHERE medicalHistoryID = ? ORDER BY startDate DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, medicalHistoryID);
            rs = psmt.executeQuery();

            while (rs.next()) {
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

        String query = "UPDATE medication SET " +
                "medicationName = ?, dosage = ?, frequency = ?, startDate = ?, notes = ? " +
                "WHERE medicationID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setString(1, medication.getMedicationName());
            psmt.setString(2, medication.getDosage());
            psmt.setString(3, medication.getFrequency());
            psmt.setDate(4, java.sql.Date.valueOf(medication.getStartDate()));
            psmt.setString(5, medication.getNotes());
            psmt.setInt(6, medication.getMedicationID());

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

    // Deletes one medication and returns true if a row was removed
    public boolean delete(int medicationID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM medication WHERE medicationID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, medicationID);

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