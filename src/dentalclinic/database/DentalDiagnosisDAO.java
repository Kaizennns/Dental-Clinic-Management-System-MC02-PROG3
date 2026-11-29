package dentalclinic.database;
import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.clinical.DentalDiagnosis;
import dentalclinic.model.enums.DiagnosisStatus;
import dentalclinic.model.enums.Severity;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DentalDiagnosisDAO {

    public int insert(int recordID, DentalDiagnosis diagnosis) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        String query = "INSERT INTO dentaldiagnosis (" +
                "recordID, conditionName, diagnosisDate, severity, diagnosisStatus, diagnosisNotes" +
                ") VALUES (?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setInt(1, recordID);
            psmt.setString(2, diagnosis.getConditionName());

            LocalDate date = (diagnosis.getDiagnosisDate() != null)
                    ? diagnosis.getDiagnosisDate()
                    : LocalDate.now();
            psmt.setDate(3, java.sql.Date.valueOf(date));

            psmt.setString(4, diagnosis.getSeverity().name());
            psmt.setString(5, diagnosis.getDiagnosisStatus().name());
            psmt.setString(6, diagnosis.getDiagnosisNotes());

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

    public ArrayList<DentalDiagnosis> getDiagnosesByRecordId(int recordID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<DentalDiagnosis> list = new ArrayList<>();

        String query = "SELECT * FROM dentaldiagnosis WHERE recordID = ? ORDER BY diagnosisDate DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, recordID);
            rs = psmt.executeQuery();

            while (rs.next()) {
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

                list.add(diagnosis);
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

    public boolean update(DentalDiagnosis diagnosis) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE dentaldiagnosis SET " +
                "conditionName = ?, diagnosisDate = ?, severity = ?, diagnosisStatus = ?, diagnosisNotes = ? " +
                "WHERE diagnosisID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setString(1, diagnosis.getConditionName());
            psmt.setDate(2, java.sql.Date.valueOf(diagnosis.getDiagnosisDate()));
            psmt.setString(3, diagnosis.getSeverity().name());
            psmt.setString(4, diagnosis.getDiagnosisStatus().name());
            psmt.setString(5, diagnosis.getDiagnosisNotes());
            psmt.setInt(6, diagnosis.getDiagnosisID());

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

    public boolean delete(int diagnosisID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM dentaldiagnosis WHERE diagnosisID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, diagnosisID);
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