package dentalclinic.database;

import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.actors.Dentist;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DentistDAO {

    // Saves a new dentist as a row in the dentist table
    // Returns the ID that MySQL generated, or -1 if no ID came back
    public int insert(Dentist dentist) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO dentist (" +
                "first_name, middle_name, last_name, contact_number, email, " +
                "dateOfBirth, sex, licenseNumber, specialization" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setString(1, dentist.getFirstName());
            psmt.setString(2, dentist.getMiddleName());
            psmt.setString(3, dentist.getLastName());
            psmt.setString(4, dentist.getContactNumber());
            psmt.setString(5, dentist.getEmail());

            if (dentist.getDateOfBirth() != null) {
                psmt.setDate(6, java.sql.Date.valueOf(dentist.getDateOfBirth()));
            } else {
                psmt.setNull(6, java.sql.Types.DATE); // no value, so MySQL stores NULL
            }

            psmt.setString(7, dentist.getSex());
            psmt.setString(8, dentist.getLicenseNumber());
            psmt.setString(9, dentist.getSpecialization());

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

    // Loads every dentist from the dentist table and returns them as an ArrayList
    public ArrayList<Dentist> getAllDentists() throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        // Holds every row we load
        ArrayList<Dentist> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM dentist ORDER BY last_name, first_name;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // executeQuery() runs the SELECT and gives back the rows it found
            rs = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (rs.next()) {
                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date sqlDob = rs.getDate("dateOfBirth");
                LocalDate dob = (sqlDob != null) ? sqlDob.toLocalDate() : null;

                // Builds the Dentist object from the columns of the current row
                Dentist d = new Dentist(
                        rs.getInt("dentistID"),
                        rs.getString("first_name"),
                        rs.getString("middle_name"),
                        rs.getString("last_name"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        dob,
                        rs.getString("sex"),
                        rs.getString("licenseNumber"),
                        rs.getString("specialization")
                );
                // Changes the database row into an object and adds it to our ArrayList
                list.add(d);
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

    // Finds one dentist using its ID and returns it, or null if there is none
    public Dentist getDentistById(int dentistID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        Dentist dentist = null;

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM dentist WHERE dentistID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, dentistID);
            // executeQuery() runs the SELECT and gives back the rows it found
            rs = psmt.executeQuery();

            if (rs.next()) {
                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date sqlDob = rs.getDate("dateOfBirth");
                LocalDate dob = (sqlDob != null) ? sqlDob.toLocalDate() : null;

                dentist = new Dentist(
                        rs.getInt("dentistID"),
                        rs.getString("first_name"),
                        rs.getString("middle_name"),
                        rs.getString("last_name"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        dob,
                        rs.getString("sex"),
                        rs.getString("licenseNumber"),
                        rs.getString("specialization")
                );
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
        return dentist;
    }

    // Updates an existing dentist row in MySQL using the information stored in the object
    // Returns true if a row was changed
    public boolean update(Dentist dentist) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE dentist SET " +
                "first_name = ?, middle_name = ?, last_name = ?, contact_number = ?, " +
                "email = ?, dateOfBirth = ?, sex = ?, licenseNumber = ?, specialization = ? " +
                "WHERE dentistID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setString(1, dentist.getFirstName());
            psmt.setString(2, dentist.getMiddleName());
            psmt.setString(3, dentist.getLastName());
            psmt.setString(4, dentist.getContactNumber());
            psmt.setString(5, dentist.getEmail());

            if (dentist.getDateOfBirth() != null) {
                psmt.setDate(6, java.sql.Date.valueOf(dentist.getDateOfBirth()));
            } else {
                psmt.setNull(6, java.sql.Types.DATE); // no value, so MySQL stores NULL
            }

            psmt.setString(7, dentist.getSex());
            psmt.setString(8, dentist.getLicenseNumber());
            psmt.setString(9, dentist.getSpecialization());
            psmt.setInt(10, dentist.getPersonID());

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

    // Deletes one dentist from the dentist table using its ID
    // Returns true if a row was removed
    public boolean delete(int dentistID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "DELETE FROM dentist WHERE dentistID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, dentistID);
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