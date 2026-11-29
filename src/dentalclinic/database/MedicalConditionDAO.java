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

        String query = "INSERT INTO medicalcondition (" +
                "medicalHistoryID, conditionName, diagnosisDate, severity, notes" +
                ") VALUES (?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setInt(1, medicalHistoryID);
            psmt.setString(2, condition.getConditionName());

            // diagnosisDate and severity are allowed to be empty
            if (condition.getDiagnosisDate() != null) {
                psmt.setDate(3, java.sql.Date.valueOf(condition.getDiagnosisDate()));
            } else {
                psmt.setNull(3, Types.DATE);
            }

            if (condition.getSeverity() != null) {
                psmt.setString(4, condition.getSeverity().name());
            } else {
                psmt.setNull(4, Types.VARCHAR);
            }

            psmt.setString(5, condition.getNotes());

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

    // Loads every condition that belongs to one medical history
    public ArrayList<MedicalCondition> getConditionsByMedicalHistoryId(int medicalHistoryID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<MedicalCondition> list = new ArrayList<>();

        String query = "SELECT * FROM medicalcondition WHERE medicalHistoryID = ? ORDER BY conditionName;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, medicalHistoryID);
            rs = psmt.executeQuery();

            while (rs.next()) {
                java.sql.Date sqlDate = rs.getDate("diagnosisDate");
                String severityStr = rs.getString("severity");

                list.add(new MedicalCondition(
                        rs.getInt("medicalConditionID"),
                        rs.getString("conditionName"),
                        sqlDate != null ? sqlDate.toLocalDate() : null,
                        severityStr != null ? Severity.valueOf(severityStr.toUpperCase()) : null,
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

    // Saves the edited condition and returns true if a row was changed
    public boolean update(MedicalCondition condition) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE medicalcondition SET " +
                "conditionName = ?, diagnosisDate = ?, severity = ?, notes = ? " +
                "WHERE medicalConditionID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setString(1, condition.getConditionName());

            if (condition.getDiagnosisDate() != null) {
                psmt.setDate(2, java.sql.Date.valueOf(condition.getDiagnosisDate()));
            } else {
                psmt.setNull(2, Types.DATE);
            }

            if (condition.getSeverity() != null) {
                psmt.setString(3, condition.getSeverity().name());
            } else {
                psmt.setNull(3, Types.VARCHAR);
            }

            psmt.setString(4, condition.getNotes());
            psmt.setInt(5, condition.getMedicalConditionID());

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

    // Deletes one condition and returns true if a row was removed.
    public boolean delete(int medicalConditionID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM medicalcondition WHERE medicalConditionID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, medicalConditionID);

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