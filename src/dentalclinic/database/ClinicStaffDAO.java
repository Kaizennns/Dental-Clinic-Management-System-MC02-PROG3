package dentalclinic.dao;

import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.AppointmentStatus;
import dentalclinic.model.transactions.Appointment;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ClinicStaffDAO {

    // Saves a new appointment as a row in the MySQL database
// Returns the Appointment, built with the appointmentID that MySQL generated
    public Appointment insert(Patient patient, Dentist dentist, ClinicStaff staff,
                              LocalDate appointmentDate, LocalTime startTime, LocalTime endTime,
                              AppointmentStatus appointmentStatus, String reasonForVisit,
                              String notes) throws SQLException {

        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;

        // Each ? is filled in below, in order
        String query = "INSERT INTO appointment (patientID, dentistID, staffID, appointmentDate, " +
                "startTime, endTime, reasonForVisit, notes, appointmentStatus) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {

            connection = DatabaseConnection.getConnection();

            // Nothing is saved for good until commit(), so a failure below can be undone
            connection.setAutoCommit(false);

            // RETURN_GENERATED_KEYS lets us read the new appointmentID that MySQL creates through AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Sets each '?' in the query, in order, to the matching value
            // The patient and dentist are required, so a null here is a mistake in the calling code
            if (patient == null || dentist == null) {
                throw new IllegalArgumentException("Patient and dentist are required.");
            }
            psmt.setInt(1, patient.getPersonID());
            psmt.setInt(2, dentist.getPersonID());

            if (staff == null) {
                psmt.setNull(3, Types.INTEGER);   // no staff: store NULL in MySQL
            } else {
                psmt.setInt(3, staff.getPersonID());
            }

            psmt.setDate(4, java.sql.Date.valueOf(appointmentDate));
            psmt.setTime(5, java.sql.Time.valueOf(startTime));
            psmt.setTime(6, java.sql.Time.valueOf(endTime));
            psmt.setString(7, reasonForVisit);
            psmt.setString(8, notes);                           // null is fine here
            psmt.setString(9, appointmentStatus.name());        // SCHEDULED, COMPLETED or CANCELLED

            // Runs a query that changes data (INSERT, UPDATE or DELETE) in the MySQL database
            psmt.executeUpdate();

            // Reads the ID that MySQL generated
            resultSet = psmt.getGeneratedKeys();

            if (!resultSet.next()) {
                throw new SQLException("No appointmentID was generated. Check that appointmentID is AUTO_INCREMENT.");
            }
            int newAppointmentID = resultSet.getInt(1);

            // Builds the Appointment now that the real ID is known
            // The constructor also validates the data (for example, end time must be after start time)
            Appointment appointment = new Appointment(newAppointmentID, patient, dentist, staff,
                    appointmentDate, startTime, endTime, appointmentStatus, reasonForVisit, notes);

            // Everything worked, so make the saved row permanent
            connection.commit();

            return appointment;

        } catch (SQLException | RuntimeException e) {
            // Something failed (for example, validation after the INSERT): undo the INSERT
            if (connection != null) {
                connection.rollback();
            }
            throw e;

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