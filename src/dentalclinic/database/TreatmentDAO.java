package dentalclinic.dao;

import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.clinical.Treatment;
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
                "treatmentDescription, cost, notes" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?);";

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
                int id = rs.getInt("treatmentID");
                String name = rs.getString("treatmentName");
                String typeName = rs.getString("treatmentType");

                java.sql.Date dateSql = rs.getDate("treatmentDate");
                LocalDate date = (dateSql != null) ? dateSql.toLocalDate() : LocalDate.now();

                String desc = rs.getString("treatmentDescription");
                String notes = rs.getString("notes");
                double savedCost = rs.getDouble("cost");

                String statusStr = rs.getString("treatmentStatus");
                TreatmentStatus status = (statusStr != null && !statusStr.isBlank())
                        ? TreatmentStatus.valueOf(statusStr.trim().toUpperCase())
                        : TreatmentStatus.PLANNED;

                Treatment t = new Treatment(id, name, date, desc, notes) {
                    @Override
                    public double computeCost() {
                        return savedCost;
                    }

                    @Override
                    public String getTypeName() {
                        return (typeName != null) ? typeName : "General";
                    }
                };
                t.setTreatmentStatus(status);
                list.add(t);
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
                "treatmentDescription = ?, cost = ?, notes = ? " +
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
            psmt.setInt(7, treatment.getTreatmentID());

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
}