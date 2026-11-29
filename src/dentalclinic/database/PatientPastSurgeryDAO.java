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

        String query = "INSERT INTO patientpastsurgeries (" +
                "medicalHistoryID, surgeryName, surgeryDate, hospitalName, notes" +
                ") VALUES (?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setInt(1, medicalHistoryID);
            psmt.setString(2, surgery.getSurgeryName());
            psmt.setDate(3, java.sql.Date.valueOf(surgery.getSurgeryDate()));
            psmt.setString(4, surgery.getHospitalName());
            psmt.setString(5, surgery.getNotes());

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

    // Loads every past surgery that belongs to one medical history
    public ArrayList<PatientPastSurgery> getSurgeriesByMedicalHistoryId(int medicalHistoryID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<PatientPastSurgery> list = new ArrayList<>();

        String query = "SELECT * FROM patientpastsurgeries WHERE medicalHistoryID = ? ORDER BY surgeryDate DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, medicalHistoryID);
            rs = psmt.executeQuery();

            while (rs.next()) {
                list.add(new PatientPastSurgery(
                        rs.getInt("patientPastSurgeryID"),
                        rs.getString("surgeryName"),
                        rs.getDate("surgeryDate").toLocalDate(),
                        rs.getString("hospitalName"),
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

    // Saves the edited surgery and returns true if a row was changed
    public boolean update(PatientPastSurgery surgery) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE patientpastsurgeries SET " +
                "surgeryName = ?, surgeryDate = ?, hospitalName = ?, notes = ? " +
                "WHERE patientPastSurgeryID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setString(1, surgery.getSurgeryName());
            psmt.setDate(2, java.sql.Date.valueOf(surgery.getSurgeryDate()));
            psmt.setString(3, surgery.getHospitalName());
            psmt.setString(4, surgery.getNotes());
            psmt.setInt(5, surgery.getSurgeryID());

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

    // Deletes one surgery and returns true if a row was removed
    public boolean delete(int patientPastSurgeryID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM patientpastsurgeries WHERE patientPastSurgeryID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, patientPastSurgeryID);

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