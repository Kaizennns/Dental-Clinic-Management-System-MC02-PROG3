package dentalclinic.dao;

import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.clinical.Tooth;
import dentalclinic.model.enums.ToothCondition;
import dentalclinic.model.enums.ToothType;

import java.sql.*;
import java.util.ArrayList;

public class ToothDAO {

    public int insert(int patientID, Tooth tooth) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        String query = "INSERT INTO tooth (" +
                "patientID, toothNumber, toothType, toothCondition, notes" +
                ") VALUES (?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setInt(1, patientID);
            psmt.setInt(2, tooth.getToothNumber());
            psmt.setString(3, tooth.getToothType().name());
            psmt.setString(4, tooth.getToothCondition().name());
            psmt.setString(5, tooth.getNotes());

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

    public ArrayList<Tooth> getTeethByPatientId(int patientID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<Tooth> list = new ArrayList<>();

        String query = "SELECT * FROM tooth WHERE patientID = ? ORDER BY toothNumber ASC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, patientID);
            rs = psmt.executeQuery();

            while (rs.next()) {
                Tooth tooth = new Tooth(
                        rs.getInt("toothID"),
                        rs.getInt("toothNumber"),
                        ToothType.valueOf(rs.getString("toothType").toUpperCase()),
                        rs.getString("notes")
                );

                String conditionStr = rs.getString("toothCondition");
                if (conditionStr != null && !conditionStr.isBlank()) {
                    tooth.setToothCondition(ToothCondition.valueOf(conditionStr.toUpperCase()));
                }

                list.add(tooth);
            }
        } finally {
            if (rs != null) rs.close();
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
        return list;
    }

    public boolean update(Tooth tooth) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE tooth SET " +
                "toothNumber = ?, toothType = ?, toothCondition = ?, notes = ? " +
                "WHERE toothID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setInt(1, tooth.getToothNumber());
            psmt.setString(2, tooth.getToothType().name());
            psmt.setString(3, tooth.getToothCondition().name());
            psmt.setString(4, tooth.getNotes());
            psmt.setInt(5, tooth.getToothID());

            return psmt.executeUpdate() > 0;
        } finally {
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }

    public boolean updateCondition(int toothID, ToothCondition condition, String notes) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE tooth SET toothCondition = ?, notes = ? WHERE toothID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setString(1, condition.name());
            psmt.setString(2, notes);
            psmt.setInt(3, toothID);

            return psmt.executeUpdate() > 0;
        } finally {
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }

    public boolean delete(int toothID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM tooth WHERE toothID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, toothID);
            return psmt.executeUpdate() > 0;
        } finally {
            if (psmt != null) psmt.close();
            if (connection != null) connection.close();
        }
    }
}