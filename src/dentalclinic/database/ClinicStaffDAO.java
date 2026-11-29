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

        String query = "INSERT INTO clinicstaff (" +
                "first_name, middle_name, last_name, contact_number, email, " +
                "dateOfBirth, sex, hireDate, role" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setString(1, staff.getFirstName());
            psmt.setString(2, staff.getMiddleName());
            psmt.setString(3, staff.getLastName());
            psmt.setString(4, staff.getContactNumber());
            psmt.setString(5, staff.getEmail());

            if (staff.getDateOfBirth() != null) {
                psmt.setDate(6, java.sql.Date.valueOf(staff.getDateOfBirth()));
            } else {
                psmt.setNull(6, java.sql.Types.DATE);
            }

            psmt.setString(7, staff.getSex());

            if (staff.getHiredate() != null) {
                psmt.setDate(8, java.sql.Date.valueOf(staff.getHiredate()));
            } else {
                psmt.setNull(8, java.sql.Types.DATE);
            }

            psmt.setString(9, staff.getRole());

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

    public ArrayList<ClinicStaff> getAllStaff() throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<ClinicStaff> list = new ArrayList<>();

        String query = "SELECT * FROM clinicstaff ORDER BY last_name, first_name;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            rs = psmt.executeQuery();

            while (rs.next()) {
                java.sql.Date sqlDob = rs.getDate("dateOfBirth");
                LocalDate dob = (sqlDob != null) ? sqlDob.toLocalDate() : null;

                java.sql.Date sqlHire = rs.getDate("hireDate");
                LocalDate hireDate = (sqlHire != null) ? sqlHire.toLocalDate() : null;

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
                list.add(s);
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

    public ClinicStaff getStaffById(int staffID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ClinicStaff staff = null;

        String query = "SELECT * FROM clinicstaff WHERE staffID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, staffID);
            rs = psmt.executeQuery();

            if (rs.next()) {
                java.sql.Date sqlDob = rs.getDate("dateOfBirth");
                LocalDate dob = (sqlDob != null) ? sqlDob.toLocalDate() : null;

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

    public boolean update(ClinicStaff staff) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE clinicstaff SET " +
                "first_name = ?, middle_name = ?, last_name = ?, contact_number = ?, " +
                "email = ?, dateOfBirth = ?, sex = ?, hireDate = ?, role = ? " +
                "WHERE staffID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setString(1, staff.getFirstName());
            psmt.setString(2, staff.getMiddleName());
            psmt.setString(3, staff.getLastName());
            psmt.setString(4, staff.getContactNumber());
            psmt.setString(5, staff.getEmail());

            if (staff.getDateOfBirth() != null) {
                psmt.setDate(6, java.sql.Date.valueOf(staff.getDateOfBirth()));
            } else {
                psmt.setNull(6, java.sql.Types.DATE);
            }

            psmt.setString(7, staff.getSex());

            if (staff.getHiredate() != null) {
                psmt.setDate(8, java.sql.Date.valueOf(staff.getHiredate()));
            } else {
                psmt.setNull(8, java.sql.Types.DATE);
            }

            psmt.setString(9, staff.getRole());
            psmt.setInt(10, staff.getPersonID());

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

    public boolean delete(int staffID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM clinicstaff WHERE staffID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, staffID);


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