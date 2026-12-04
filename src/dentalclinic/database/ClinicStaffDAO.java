package dentalclinic.database;

import dentalclinic.model.actors.ClinicStaff;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ClinicStaffDAO {

    // Saves a new clinic staff member as a row in the clinicstaff table
    // Returns the staffID that MySQL generated, or -1 if no ID came back
    public int insert(ClinicStaff staff) throws SQLException {
        if (staff == null) {
            throw new IllegalArgumentException("Staff cannot be null.");
        }

        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO clinicstaff (" +
                "first_name, middle_name, last_name, contact_number, email, " +
                "dateOfBirth, sex, hireDate, role" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setString(1, staff.getFirstName());
            psmt.setString(2, staff.getMiddleName());
            psmt.setString(3, staff.getLastName());
            psmt.setString(4, staff.getContactNumber());
            psmt.setString(5, staff.getEmail());

            if (staff.getDateOfBirth() != null) {
                psmt.setDate(6, java.sql.Date.valueOf(staff.getDateOfBirth()));
            } else {
                psmt.setNull(6, java.sql.Types.DATE); // no value, so MySQL stores NULL
            }

            psmt.setString(7, staff.getSex());

            if (staff.getHiredate() != null) {
                psmt.setDate(8, java.sql.Date.valueOf(staff.getHiredate()));
            } else {
                psmt.setNull(8, java.sql.Types.DATE); // no value, so MySQL stores NULL
            }

            psmt.setString(9, staff.getRole());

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

    // Loads every clinic staff member from the clinicstaff table and returns them as an ArrayList
    public ArrayList<ClinicStaff> getAllStaff() throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        // Holds every row we load
        ArrayList<ClinicStaff> list = new ArrayList<>();

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM clinicstaff ORDER BY last_name, first_name;";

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

                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date sqlHire = rs.getDate("hireDate");
                LocalDate hireDate = (sqlHire != null) ? sqlHire.toLocalDate() : null;

                // Builds the ClinicStaff object from the columns of the current row
                ClinicStaff s = new ClinicStaff(
                        rs.getInt("staffID"),
                        rs.getString("first_name"),
                        rs.getString("middle_name"),
                        rs.getString("last_name"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        dob,
                        rs.getString("sex"),
                        hireDate,
                        rs.getString("role")
                );
                // Changes the database row into an object and adds it to our ArrayList
                list.add(s);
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

    // Finds one clinic staff member using its ID and returns it, or null if there is none
    public ClinicStaff getStaffById(int staffID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ClinicStaff staff = null;

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT * FROM clinicstaff WHERE staffID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, staffID);
            // executeQuery() runs the SELECT and gives back the rows it found
            rs = psmt.executeQuery();

            if (rs.next()) {
                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date sqlDob = rs.getDate("dateOfBirth");
                LocalDate dob = (sqlDob != null) ? sqlDob.toLocalDate() : null;

                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date sqlHire = rs.getDate("hireDate");
                LocalDate hireDate = (sqlHire != null) ? sqlHire.toLocalDate() : null;

                staff = new ClinicStaff(
                        rs.getInt("staffID"),
                        rs.getString("first_name"),
                        rs.getString("middle_name"),
                        rs.getString("last_name"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        dob,
                        rs.getString("sex"),
                        hireDate,
                        rs.getString("role")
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
        return staff;
    }

    // Updates an existing clinic staff member row in MySQL using the information stored in the object
    // Returns true if a row was changed
    public boolean update(ClinicStaff staff) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // Each ? is filled in below, in order
        String query = "UPDATE clinicstaff SET " +
                "first_name = ?, middle_name = ?, last_name = ?, contact_number = ?, " +
                "email = ?, dateOfBirth = ?, sex = ?, hireDate = ?, role = ? " +
                "WHERE staffID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Assigns the new values to each (?) mark in our SQL UPDATE query
            psmt.setString(1, staff.getFirstName());
            psmt.setString(2, staff.getMiddleName());
            psmt.setString(3, staff.getLastName());
            psmt.setString(4, staff.getContactNumber());
            psmt.setString(5, staff.getEmail());

            if (staff.getDateOfBirth() != null) {
                psmt.setDate(6, java.sql.Date.valueOf(staff.getDateOfBirth()));
            } else {
                psmt.setNull(6, java.sql.Types.DATE); // no value, so MySQL stores NULL
            }

            psmt.setString(7, staff.getSex());

            if (staff.getHiredate() != null) {
                psmt.setDate(8, java.sql.Date.valueOf(staff.getHiredate()));
            } else {
                psmt.setNull(8, java.sql.Types.DATE); // no value, so MySQL stores NULL
            }

            psmt.setString(9, staff.getRole());
            psmt.setInt(10, staff.getPersonID());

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

    // Deletes one clinic staff member from the clinicstaff table using its ID
    // Returns true if a row was removed
    public boolean delete(int staffID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "DELETE FROM clinicstaff WHERE staffID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, staffID);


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