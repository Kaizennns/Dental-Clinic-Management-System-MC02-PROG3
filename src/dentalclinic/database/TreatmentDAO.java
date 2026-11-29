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

    public int insert(int recordID, Treatment treatment) throws SQLException {
        if (treatment == null) {
            throw new IllegalArgumentException("Treatment cannot be null.");
        }

        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        String query = "INSERT INTO treatment (" +
                "recordID, treatmentName, treatmentType, treatmentStatus, treatmentDate, " +
                "treatmentDescription, cost, notes, " +
                "restorationClass, withBase, cleaningType, hasNicotineStains, " +
                "extractionCategory, extraAnesthesiaCount, requiresSuturing" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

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

    public ArrayList<Treatment> getTreatmentsByRecordId(int recordID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<Treatment> list = new ArrayList<>();

        String query = "SELECT * FROM treatment WHERE recordID = ? ORDER BY treatmentDate DESC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, recordID);
            rs = psmt.executeQuery();

            while (rs.next()) {
                java.sql.Date dateSql = rs.getDate("treatmentDate");
                LocalDate date = (dateSql != null) ? dateSql.toLocalDate() : LocalDate.now();

                String statusStr = rs.getString("treatmentStatus");
                TreatmentStatus status = (statusStr != null && !statusStr.isBlank())
                        ? TreatmentStatus.valueOf(statusStr.trim().toUpperCase())
                        : TreatmentStatus.PLANNED;

                Treatment treatment = buildTreatment(
                        rs.getInt("treatmentID"),
                        rs.getString("treatmentName"),
                        rs.getString("treatmentType"),
                        date,
                        rs.getString("treatmentDescription"),
                        rs.getString("notes"),
                        status,
                        rs.getDouble("cost"),
                        rs.getString("restorationClass"),
                        getNullableBoolean(rs, "withBase"),
                        rs.getString("cleaningType"),
                        getNullableBoolean(rs, "hasNicotineStains"),
                        rs.getString("extractionCategory"),
                        getNullableInt(rs, "extraAnesthesiaCount"),
                        getNullableBoolean(rs, "requiresSuturing"));

                list.add(treatment);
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

    public boolean update(Treatment treatment) throws SQLException {
        if (treatment == null) {
            throw new IllegalArgumentException("Treatment cannot be null.");
        }

        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE treatment SET " +
                "treatmentName = ?, treatmentStatus = ?, treatmentDate = ?, " +
                "treatmentDescription = ?, cost = ?, notes = ?, " +
                "restorationClass = ?, withBase = ?, cleaningType = ?, hasNicotineStains = ?, " +
                "extractionCategory = ?, extraAnesthesiaCount = ?, requiresSuturing = ? " +
                "WHERE treatmentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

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

    public boolean updateStatus(int treatmentID, TreatmentStatus status) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE treatment SET treatmentStatus = ? WHERE treatmentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setString(1, status != null ? status.name() : TreatmentStatus.PLANNED.name());
            psmt.setInt(2, treatmentID);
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

    public boolean delete(int treatmentID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM treatment WHERE treatmentID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, treatmentID);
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

    private void bindSubtypeFields(PreparedStatement psmt, int start, Treatment treatment) throws SQLException {
        psmt.setNull(start, Types.VARCHAR);
        psmt.setNull(start + 1, Types.BOOLEAN);
        psmt.setNull(start + 2, Types.VARCHAR);
        psmt.setNull(start + 3, Types.BOOLEAN);
        psmt.setNull(start + 4, Types.VARCHAR);
        psmt.setNull(start + 5, Types.INTEGER);
        psmt.setNull(start + 6, Types.BOOLEAN);

        if (treatment instanceof Filling filling) {
            psmt.setString(start, filling.getRestorationClass().name());
            psmt.setBoolean(start + 1, filling.isWithBase());
        } else if (treatment instanceof Cleaning cleaning) {
            psmt.setString(start + 2, cleaning.getCleaningType().name());
            psmt.setBoolean(start + 3, cleaning.hasNicotineStatus());
        } else if (treatment instanceof Extraction extraction) {
            psmt.setString(start + 4, extraction.getExtractionCategory().name());
            psmt.setInt(start + 5, extraction.getExtraAnesthesiaCount());
            psmt.setBoolean(start + 6, extraction.isRequiresSuturing());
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
            };
        }

        treatment.setTreatmentStatus(status);
        return treatment;
    }

    private Boolean getNullableBoolean(ResultSet rs, String column) throws SQLException {
        boolean value = rs.getBoolean(column);
        return rs.wasNull() ? null : value;
    }

    private Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}