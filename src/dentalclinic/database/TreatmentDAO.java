package dentalclinic.database;

import dentalclinic.model.clinical.Cleaning;
import dentalclinic.model.clinical.Extraction;
import dentalclinic.model.clinical.Filling;
import dentalclinic.model.clinical.Treatment;
import dentalclinic.model.enums.CleaningType;
import dentalclinic.model.enums.ExtractionCategory;
import dentalclinic.model.enums.RestorationClass;
import dentalclinic.model.enums.TreatmentStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class TreatmentDAO {

    // Saves a new treatment as a row in the treatment table
    // Returns the ID that MySQL generated, or -1 if no ID came back
    public int insert(int recordID, Treatment treatment) throws SQLException {
        if (treatment == null) {
            throw new IllegalArgumentException("Treatment cannot be null.");
        }

        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO treatment (" +
                "recordID, treatmentName, treatmentType, treatmentStatus, treatmentDate, " +
                "treatmentDescription, cost, notes, " +
                "restorationClass, withBase, cleaningType, hasNicotineStains, " +
                "extractionCategory, extraAnesthesiaCount, requiresSuturing" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, recordID);
            psmt.setString(2, treatment.getTreatmentName());
            psmt.setString(3, treatment.getTypeName());
            psmt.setString(4, treatment.getTreatmentStatus() != null
                    ? treatment.getTreatmentStatus().name()
                    : TreatmentStatus.PLANNED.name());

            LocalDate date = (treatment.getTreatmentDate() != null)
                    ? treatment.getTreatmentDate()
                    : LocalDate.now();
            psmt.setDate(5, java.sql.Date.valueOf(date));

            psmt.setString(6, treatment.getTreatmentDescription());
            psmt.setDouble(7, treatment.getCost());
            psmt.setString(8, treatment.getNotes());

            // Parameters 9 to 15 are the columns that belong to one specific treatment type
            bindSubtypeFields(psmt, 9, treatment);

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

    // Loads every treatment that belongs to one dental record, newest first
    public ArrayList<Treatment> getTreatmentsByRecordId(int recordID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        // Holds every row we load
        ArrayList<Treatment> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM treatment WHERE recordID = ? AND isArchived = FALSE ORDER BY treatmentDate DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, recordID);
            // executeQuery() runs the SELECT and gives back the rows it found
            resultSet = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (resultSet.next()) {
                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date dateSql = resultSet.getDate("treatmentDate");
                LocalDate date = (dateSql != null) ? dateSql.toLocalDate() : LocalDate.now();

                String statusStr = resultSet.getString("treatmentStatus");
                TreatmentStatus status = (statusStr != null && !statusStr.isBlank())
                        ? TreatmentStatus.valueOf(statusStr.trim().toUpperCase())
                        : TreatmentStatus.PLANNED;

                Treatment treatment = buildTreatment(
                        resultSet.getInt("treatmentID"),
                        resultSet.getString("treatmentName"),
                        resultSet.getString("treatmentType"),
                        date,
                        resultSet.getString("treatmentDescription"),
                        resultSet.getString("notes"),
                        status,
                        resultSet.getDouble("cost"),
                        resultSet.getString("restorationClass"),
                        getNullableBoolean(resultSet, "withBase"),
                        resultSet.getString("cleaningType"),
                        getNullableBoolean(resultSet, "hasNicotineStains"),
                        resultSet.getString("extractionCategory"),
                        getNullableInt(resultSet, "extraAnesthesiaCount"),
                        getNullableBoolean(resultSet, "requiresSuturing"));

                // Changes the database row into an object and adds it to our ArrayList
                list.add(treatment);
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
        return list;
    }

    // Changes the details of one treatment. The type-specific columns are filled by the treatment itself
    public boolean update(Treatment treatment) throws SQLException {
        if (treatment == null) {
            throw new IllegalArgumentException("Treatment cannot be null.");
        }

        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE treatment SET " +
                "treatmentName = ?, treatmentStatus = ?, treatmentDate = ?, " +
                "treatmentDescription = ?, cost = ?, notes = ?, " +
                "restorationClass = ?, withBase = ?, cleaningType = ?, hasNicotineStains = ?, " +
                "extractionCategory = ?, extraAnesthesiaCount = ?, requiresSuturing = ? " +
                "WHERE treatmentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setString(1, treatment.getTreatmentName());
            psmt.setString(2, treatment.getTreatmentStatus() != null
                    ? treatment.getTreatmentStatus().name()
                    : TreatmentStatus.PLANNED.name());

            LocalDate date = (treatment.getTreatmentDate() != null)
                    ? treatment.getTreatmentDate()
                    : LocalDate.now();
            psmt.setDate(3, java.sql.Date.valueOf(date));

            psmt.setString(4, treatment.getTreatmentDescription());
            psmt.setDouble(5, treatment.getCost());
            psmt.setString(6, treatment.getNotes());

            // Parameters 7 to 13 are the type-specific columns
            bindSubtypeFields(psmt, 7, treatment);

            psmt.setInt(14, treatment.getTreatmentID());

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

    // Changes only the status of one treatment (PLANNED, SCHEDULED, COMPLETED, and so on)
    public boolean updateStatus(int treatmentID, TreatmentStatus status) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE treatment SET treatmentStatus = ? WHERE treatmentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setString(1, status != null ? status.name() : TreatmentStatus.PLANNED.name());
            psmt.setInt(2, treatmentID);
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

    // Deletes one treatment from the treatment table using its ID
    // Returns true if a row was removed
    public boolean delete(int treatmentID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "UPDATE treatment SET isArchived = TRUE WHERE treatmentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, treatmentID);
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

    // Assigns each treatment's subtype-specific values to their corresponding SQL parameter placeholders
    // Uses null for columns that do not apply to the current treatment type
    private void bindSubtypeFields(PreparedStatement psmt, int start, Treatment treatment) throws SQLException {
        // returns an array containing the values for that specific treatment's subtype columns in fixed slot order
        Object[] values = treatment.getSubtypeColumnValues();

        for (int columnIndex = 0; columnIndex < Treatment.SUBTYPE_COLUMN_COUNT; columnIndex++) {
            psmt.setObject(start + columnIndex, values[columnIndex]); // Fills each ? slot with its value (or SQL NULL if null)
        }
    }

    // Rebuilds the right Treatment subclass from one database row.
    // Choosing which class to construct from the stored type name is fine; the cost is still
    // computed by the subclass itself (computeCost), not by a switch.
    // Old rows saved before the type-specific columns existed fall back to a plain Treatment
    // that only knows its saved cost, so nothing crashes.
    static Treatment buildTreatment(int id, String name, String typeName, LocalDate date,
                                    String description, String notes, TreatmentStatus status,
                                    double savedCost,
                                    String restorationClass, Boolean withBase,
                                    String cleaningType, Boolean hasNicotineStains,
                                    String extractionCategory, Integer extraAnesthesiaCount,
                                    Boolean requiresSuturing) {

        Treatment treatment = null;

        if ("Filling".equals(typeName) && restorationClass != null) {
            treatment = new Filling(id, name, date, description, notes,
                    RestorationClass.valueOf(restorationClass.trim().toUpperCase()),
                    Boolean.TRUE.equals(withBase));

        } else if ("Cleaning".equals(typeName) && cleaningType != null) {
            treatment = new Cleaning(id, name, date, description, notes,
                    CleaningType.valueOf(cleaningType.trim().toUpperCase()),
                    Boolean.TRUE.equals(hasNicotineStains));

        } else if ("Extraction".equals(typeName) && extractionCategory != null) {
            treatment = new Extraction(id, name, date, description, notes,
                    ExtractionCategory.valueOf(extractionCategory.trim().toUpperCase()),
                    extraAnesthesiaCount != null ? extraAnesthesiaCount : 0,
                    Boolean.TRUE.equals(requiresSuturing));
        }

        if (treatment == null) {
            final String fallbackType = (typeName != null) ? typeName : "General";
            treatment = new Treatment(id, name, date, description, notes) {
                @Override
                public double computeCost() {
                    return savedCost;
                }

                @Override
                public String getTypeName() {
                    return fallbackType;
                }

                @Override
                public Object[] getSubtypeColumnValues() {
                    return new Object[SUBTYPE_COLUMN_COUNT]; // fallback type has no type-specific columns
                }
            };
        }

        treatment.setTreatmentStatus(status);
        return treatment;
    }

    // Reads a boolean column but gives back null if the column is NULL in MySQL
    private Boolean getNullableBoolean(ResultSet resultSet, String column) throws SQLException {
        boolean value = resultSet.getBoolean(column);
        return resultSet.wasNull() ? null : value;
    }

    // Reads an int column but gives back null if the column is NULL in MySQL
    private Integer getNullableInt(ResultSet resultSet, String column) throws SQLException {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }
}