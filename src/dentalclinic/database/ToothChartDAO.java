package dentalclinic.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

// Reads the diagnoses and treatments linked to one tooth (used by the tooth chart inspector)
public class ToothChartDAO {

    // Each row: {conditionName, diagnosisDate, severity, diagnosisStatus, diagnosisNotes}, newest first
    public ArrayList<String[]> getDiagnosesForTooth(int toothID) throws SQLException {
        String query = "SELECT d.conditionName, d.diagnosisDate, d.severity, "
                + "d.diagnosisStatus, d.diagnosisNotes "
                + "FROM diagnosis_affects_tooth dat "
                + "JOIN dentaldiagnosis d ON d.diagnosisID = dat.diagnosisID "
                + "WHERE dat.toothID = ? "
                + "ORDER BY d.diagnosisDate DESC, d.diagnosisID DESC;";

        ArrayList<String[]> rows = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            psmt.setInt(1, toothID);

            try (ResultSet rs = psmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("conditionName"),
                            String.valueOf(rs.getDate("diagnosisDate")),
                            rs.getString("severity"),
                            rs.getString("diagnosisStatus"),
                            rs.getString("diagnosisNotes")
                    });
                }
            }
        }
        return rows;
    }

    // Each row: {treatmentName, treatmentStatus, treatmentDate, treatmentDescription}, newest first
    public ArrayList<String[]> getTreatmentsForTooth(int toothID) throws SQLException {
        String query = "SELECT t.treatmentName, t.treatmentStatus, t.treatmentDate, "
                + "t.treatmentDescription "
                + "FROM tooth_receives_treatment trt "
                + "JOIN treatment t ON t.treatmentID = trt.treatmentID "
                + "WHERE trt.toothID = ? "
                + "ORDER BY t.treatmentDate DESC, t.treatmentID DESC;";

        ArrayList<String[]> rows = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            psmt.setInt(1, toothID);

            try (ResultSet rs = psmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("treatmentName"),
                            rs.getString("treatmentStatus"),
                            String.valueOf(rs.getDate("treatmentDate")),
                            rs.getString("treatmentDescription")
                    });
                }
            }
        }
        return rows;
    }

    // Saves a finding in one transaction: the diagnosis, its link to the tooth, and the tooth's
    // new condition/notes. Either everything is saved or nothing is.
    // newToothCondition = null leaves the tooth's current condition unchanged.
    // Returns the new diagnosis ID.
    public int logFinding(int recordID, int toothID, String conditionName, LocalDate diagnosisDate,
                          String severity, String diagnosisStatus, String diagnosisNotes,
                          String newToothCondition, String toothNotes) throws SQLException {

        String insertDiagnosis = "INSERT INTO dentaldiagnosis (recordID, conditionName, "
                + "diagnosisDate, severity, diagnosisStatus, diagnosisNotes) VALUES (?, ?, ?, ?, ?, ?);";
        String linkTooth = "INSERT INTO diagnosis_affects_tooth (diagnosisID, toothID) VALUES (?, ?);";
        String updateTooth = newToothCondition == null
                ? "UPDATE tooth SET notes = ? WHERE toothID = ?;"
                : "UPDATE tooth SET toothCondition = ?, notes = ? WHERE toothID = ?;";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int diagnosisID = -1;

                try (PreparedStatement psmt = connection.prepareStatement(
                        insertDiagnosis, Statement.RETURN_GENERATED_KEYS)) {
                    psmt.setInt(1, recordID);
                    psmt.setString(2, conditionName);
                    psmt.setDate(3, java.sql.Date.valueOf(diagnosisDate));
                    psmt.setString(4, severity);
                    psmt.setString(5, diagnosisStatus);
                    psmt.setString(6, diagnosisNotes);
                    psmt.executeUpdate();

                    try (ResultSet keys = psmt.getGeneratedKeys()) {
                        if (keys.next()) {
                            diagnosisID = keys.getInt(1);
                        }
                    }
                }

                if (diagnosisID <= 0) {
                    throw new SQLException("The diagnosis could not be saved.");
                }

                try (PreparedStatement psmt = connection.prepareStatement(linkTooth)) {
                    psmt.setInt(1, diagnosisID);
                    psmt.setInt(2, toothID);
                    psmt.executeUpdate();
                }

                try (PreparedStatement psmt = connection.prepareStatement(updateTooth)) {
                    if (newToothCondition == null) {
                        psmt.setString(1, toothNotes);
                        psmt.setInt(2, toothID);
                    } else {
                        psmt.setString(1, newToothCondition);
                        psmt.setString(2, toothNotes);
                        psmt.setInt(3, toothID);
                    }
                    psmt.executeUpdate();
                }

                connection.commit();
                return diagnosisID;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Tooth numbers a treatment was done on, for example "14" or "14, 30". Returns "—" if none.
    public String getToothNumbersForTreatment(int treatmentID) throws SQLException {
        String query = "SELECT t.toothNumber "
                + "FROM tooth_receives_treatment trt "
                + "JOIN tooth t ON t.toothID = trt.toothID "
                + "WHERE trt.treatmentID = ? "
                + "ORDER BY t.toothNumber;";

        StringBuilder numbers = new StringBuilder();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            psmt.setInt(1, treatmentID);

            try (ResultSet rs = psmt.executeQuery()) {
                while (rs.next()) {
                    if (numbers.length() > 0) {
                        numbers.append(", ");
                    }
                    numbers.append(rs.getInt("toothNumber"));
                }
            }
        }
        return numbers.length() == 0 ? "—" : numbers.toString();
    }

    // Tooth numbers a diagnosis is linked to
    public ArrayList<Integer> getToothNumbersForDiagnosis(int diagnosisID) throws SQLException {
        String query = "SELECT t.toothNumber "
                + "FROM diagnosis_affects_tooth dat "
                + "JOIN tooth t ON t.toothID = dat.toothID "
                + "WHERE dat.diagnosisID = ? "
                + "ORDER BY t.toothNumber;";

        ArrayList<Integer> numbers = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            psmt.setInt(1, diagnosisID);

            try (ResultSet rs = psmt.executeQuery()) {
                while (rs.next()) {
                    numbers.add(rs.getInt("toothNumber"));
                }
            }
        }
        return numbers;
    }

    // Links a treatment to the tooth it was done on
    public boolean linkTreatmentToTooth(int toothID, int treatmentID) throws SQLException {
        String query = "INSERT INTO tooth_receives_treatment (toothID, treatmentID) VALUES (?, ?);";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            psmt.setInt(1, toothID);
            psmt.setInt(2, treatmentID);
            return psmt.executeUpdate() > 0;
        }
    }
}