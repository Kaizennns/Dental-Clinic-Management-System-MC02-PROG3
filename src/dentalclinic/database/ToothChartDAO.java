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
        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT d.conditionName, d.diagnosisDate, d.severity, "
                + "d.diagnosisStatus, d.diagnosisNotes "
                + "FROM diagnosis_affects_tooth dat "
                + "JOIN dentaldiagnosis d ON d.diagnosisID = dat.diagnosisID "
                + "WHERE dat.toothID = ? AND d.isArchived = FALSE "
                + "ORDER BY d.diagnosisDate DESC, d.diagnosisID DESC;";

        // Holds every row we load
        ArrayList<String[]> rows = new ArrayList<>();

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, toothID);

            // Runs the SELECT and goes through the rows it gives back
            try (ResultSet rs = psmt.executeQuery()) {
                // Goes through the rows of the ResultSet one by one until there are no more rows
                while (rs.next()) {
                    // Changes the database row into an object and adds it to our ArrayList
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
        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT t.treatmentName, t.treatmentStatus, t.treatmentDate, "
                + "t.treatmentDescription "
                + "FROM tooth_receives_treatment trt "
                + "JOIN treatment t ON t.treatmentID = trt.treatmentID "
                + "WHERE trt.toothID = ? AND t.isArchived = FALSE "
                + "ORDER BY t.treatmentDate DESC, t.treatmentID DESC;";

        // Holds every row we load
        ArrayList<String[]> rows = new ArrayList<>();

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, toothID);

            // Runs the SELECT and goes through the rows it gives back
            try (ResultSet rs = psmt.executeQuery()) {
                // Goes through the rows of the ResultSet one by one until there are no more rows
                while (rs.next()) {
                    // Changes the database row into an object and adds it to our ArrayList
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
            connection.setAutoCommit(false); // starts a transaction: nothing is saved until we commit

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
                    // executeUpdate() runs the query that changes the data in the table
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

                connection.commit(); // everything worked, so save all the changes
                return diagnosisID;

            } catch (SQLException e) {
                connection.rollback(); // something failed, so undo all the changes
                throw e;
            }
        }
    }

    // Tooth numbers a treatment was done on, for example "14" or "14, 30". Returns "—" if none.
    public String getToothNumbersForTreatment(int treatmentID) throws SQLException {
        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT t.toothNumber "
                + "FROM tooth_receives_treatment trt "
                + "JOIN tooth t ON t.toothID = trt.toothID "
                + "WHERE trt.treatmentID = ? "
                + "ORDER BY t.toothNumber;";

        StringBuilder numbers = new StringBuilder();

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, treatmentID);

            // Runs the SELECT and goes through the rows it gives back
            try (ResultSet rs = psmt.executeQuery()) {
                // Goes through the rows of the ResultSet one by one until there are no more rows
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
        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT t.toothNumber "
                + "FROM diagnosis_affects_tooth dat "
                + "JOIN tooth t ON t.toothID = dat.toothID "
                + "WHERE dat.diagnosisID = ? "
                + "ORDER BY t.toothNumber;";

        // Holds every row we load
        ArrayList<Integer> numbers = new ArrayList<>();

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, diagnosisID);

            // Runs the SELECT and goes through the rows it gives back
            try (ResultSet rs = psmt.executeQuery()) {
                // Goes through the rows of the ResultSet one by one until there are no more rows
                while (rs.next()) {
                    // Changes the database row into an object and adds it to our ArrayList
                    numbers.add(rs.getInt("toothNumber"));
                }
            }
        }
        return numbers;
    }

    // Links a treatment to the tooth it was done on
    public boolean linkTreatmentToTooth(int toothID, int treatmentID) throws SQLException {
        // Each ? is filled in below, in order
        String query = "INSERT INTO tooth_receives_treatment (toothID, treatmentID) VALUES (?, ?);";

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(query)) {

            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, toothID);
            psmt.setInt(2, treatmentID);
            return psmt.executeUpdate() > 0; // Returns true if at least one row was affected
        }
    }
}