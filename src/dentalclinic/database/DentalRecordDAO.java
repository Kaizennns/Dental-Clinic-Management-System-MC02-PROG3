package dentalclinic.dao;

import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalDiagnosis;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.VisitType;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DentalRecordDAO {

    public int insert(DentalRecord record) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        String query = "INSERT INTO dentalrecord (" +
                "patientID, dentistID, recordDate, bloodPressure, visitType, clinicalNotes" +
                ") VALUES (?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setInt(1, record.getPatient().getPersonID());
            psmt.setInt(2, record.getDentist().getPersonID());

            LocalDate date = (record.getRecordDate() != null) ? record.getRecordDate() : LocalDate.now();
            psmt.setDate(3, java.sql.Date.valueOf(date));

            psmt.setString(4, record.getBloodPressure());
            psmt.setString(5, record.getVisitType().name());
            psmt.setString(6, record.getClinicalNotes());

            if (psmt.executeUpdate() > 0) {
                resultSet = psmt.getGeneratedKeys();
                if (resultSet.next()) {
                    generatedID = resultSet.getInt(1);
                }
            }
        } finally {
            if (resultSet != null) resultSet.close();
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
        return generatedID;
    }

    public ArrayList<DentalRecord> getAllDentalRecords() throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<DentalRecord> list = new ArrayList<>();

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
                "ORDER BY r.recordDate DESC, r.recordID DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            rs = psmt.executeQuery();

            while (rs.next()) {
                java.sql.Date pDobSql = rs.getDate("p_dob");
                LocalDate pDob = (pDobSql != null) ? pDobSql.toLocalDate() : null;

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

                java.sql.Date dDobSql = rs.getDate("d_dob");
                LocalDate dDob = (dDobSql != null) ? dDobSql.toLocalDate() : null;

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

                DentalRecord record = new DentalRecord(
                        rs.getInt("recordID"),
                        patient,
                        dentist,
                        rs.getString("bloodPressure"),
                        VisitType.valueOf(rs.getString("visitType").toUpperCase()),
                        rs.getString("clinicalNotes")
                );

                java.sql.Date recDateSql = rs.getDate("recordDate");
                if (recDateSql != null) {
                    record.setRecordDate(recDateSql.toLocalDate());
                }

                list.add(record);
            }
        } finally {
            if (rs != null) rs.close();
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
        return list;
    }

    public boolean update(DentalRecord record) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE dentalrecord SET " +
                "dentistID = ?, bloodPressure = ?, visitType = ?, clinicalNotes = ? " +
                "WHERE recordID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setInt(1, record.getDentist().getPersonID());
            psmt.setString(2, record.getBloodPressure());
            psmt.setString(3, record.getVisitType().name());
            psmt.setString(4, record.getClinicalNotes());
            psmt.setInt(5, record.getRecordID());

            return psmt.executeUpdate() > 0;
        } finally {
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }

    public boolean delete(int recordID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM dentalrecord WHERE recordID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, recordID);
            return psmt.executeUpdate() > 0;
        } finally {
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }

    public int addDiagnosis(int dentalRecordID, DentalDiagnosis diagnosis) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        String query = "INSERT INTO dentaldiagnosis (" +
                "dentalRecordID, conditionName, diagnosisDate, severity, dianosisNotes, diagnosisStatus" +
                ") VALUES (?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setInt(1, dentalRecordID);
            psmt.setString(2, diagnosis.getConditionName());

            LocalDate diagDate = (diagnosis.getDiagnosisDate() != null)
                    ? diagnosis.getDiagnosisDate()
                    : LocalDate.now();
            psmt.setDate(3, java.sql.Date.valueOf(diagDate));

            psmt.setString(4, diagnosis.getSeverity().name());
            psmt.setString(5, diagnosis.getDiagnosisNotes());
            psmt.setString(6, diagnosis.getDiagnosisStatus().name());

            if (psmt.executeUpdate() > 0) {
                resultSet = psmt.getGeneratedKeys();
                if (resultSet.next()) {
                    generatedID = resultSet.getInt(1);
                }
            }
        } finally {
            if (resultSet != null) resultSet.close();
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
        return generatedID;
    }
}