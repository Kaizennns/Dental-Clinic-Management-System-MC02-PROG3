package dentalclinic.database;

import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.clinical.Tooth;
import dentalclinic.model.enums.ToothCondition;
import dentalclinic.model.enums.ToothType;

import java.sql.*;
import java.util.ArrayList;

public class ToothDAO {

    // Saves a new tooth as a row in the tooth table
    // Returns the ID that MySQL generated, or -1 if no ID came back
    public int insert(int patientID, Tooth tooth) throws SQLException {
        if (tooth == null) {
            throw new IllegalArgumentException("Tooth cannot be null.");
        }

        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO tooth (" +
                "patientID, toothNumber, toothType, toothCondition, notes" +
                ") VALUES (?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, patientID);
            psmt.setInt(2, tooth.getToothNumber());
            psmt.setString(3, tooth.getToothType() != null ? tooth.getToothType().name() : ToothType.MOLAR.name());
            psmt.setString(4, tooth.getToothCondition() != null ? tooth.getToothCondition().name() : ToothCondition.HEALTHY.name());
            psmt.setString(5, tooth.getNotes());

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

    // Loads the teeth of one patient in order of tooth number (1 to 32)
    public ArrayList<Tooth> getTeethByPatientId(int patientID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        // Holds every row we load
        ArrayList<Tooth> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM tooth WHERE patientID = ? ORDER BY toothNumber ASC;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, patientID);
            // executeQuery() runs the SELECT and gives back the rows it found
            rs = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (rs.next()) {
                String typeStr = rs.getString("toothType");
                ToothType toothType = (typeStr != null && !typeStr.isBlank())
                        ? ToothType.valueOf(typeStr.trim().toUpperCase())
                        : ToothType.MOLAR;

                Tooth tooth = new Tooth(
                        rs.getInt("toothID"),
                        rs.getInt("toothNumber"),
                        toothType,
                        rs.getString("notes")
                );

                String conditionStr = rs.getString("toothCondition");
                if (conditionStr != null && !conditionStr.isBlank()) {
                    tooth.setToothCondition(ToothCondition.valueOf(conditionStr.trim().toUpperCase()));
                }

                // Changes the database row into an object and adds it to our ArrayList
                list.add(tooth);
            }
        } finally {
            // Closes our database resources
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

    // Updates an existing tooth row in MySQL using the information stored in the object
    // Returns true if a row was changed
    public boolean update(Tooth tooth) throws SQLException {
        if (tooth == null) {
            throw new IllegalArgumentException("Tooth cannot be null.");
        }

        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE tooth SET " +
                "toothNumber = ?, toothType = ?, toothCondition = ?, notes = ? " +
                "WHERE toothID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setInt(1, tooth.getToothNumber());
            psmt.setString(2, tooth.getToothType() != null ? tooth.getToothType().name() : ToothType.MOLAR.name());
            psmt.setString(3, tooth.getToothCondition() != null ? tooth.getToothCondition().name() : ToothCondition.HEALTHY.name());
            psmt.setString(4, tooth.getNotes());
            psmt.setInt(5, tooth.getToothID());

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

    // Changes only the condition and notes of one tooth (for example HEALTHY to DECAYED)
    public boolean updateCondition(int toothID, ToothCondition condition, String notes) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE tooth SET toothCondition = ?, notes = ? WHERE toothID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setString(1, condition != null ? condition.name() : ToothCondition.HEALTHY.name());
            psmt.setString(2, notes);
            psmt.setInt(3, toothID);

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

    // Deletes one tooth from the tooth table using its ID
    // Returns true if a row was removed
    public boolean delete(int toothID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "DELETE FROM tooth WHERE toothID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, toothID);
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
}