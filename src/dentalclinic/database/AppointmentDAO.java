package dentalclinic.database;

import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.AppointmentStatus;
import dentalclinic.model.transactions.Appointment;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class AppointmentDAO {

    // Loads every appointment from MySQL Appointment table and returns them as an ArrayList of Appointment objects
    public ArrayList <Appointment> getAllAppointments(ArrayList <Patient> patients,
                                                      ArrayList <Dentist> dentists,
                                                      ArrayList <ClinicStaff> staffs) throws SQLException {

        ArrayList<Appointment> appointments = new ArrayList<>();
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;

        // Retrieves every column of the appointment table from the MySQL Database
        String query = "SELECT appointmentID, patientID, dentistID, staffID, " +
                "appointmentDate, startTime, endTime, reasonForVisit, notes, appointmentStatus " +
                "FROM appointment WHERE isArchived = FALSE";

        try {

            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            resultSet = psmt.executeQuery();

            while (resultSet.next()) {

                int appointmentID = resultSet.getInt("appointmentID");

                //
                try {
                    Patient patient = findPatient(patients, resultSet.getInt("patientID")); // Finds the patient associated with the appointment
                    Dentist dentist = findDentist(dentists, resultSet.getInt("dentistID")); // Finds the dentist associated with the appointment
                    ClinicStaff staff = findStaff(staffs, resultSet.getInt("staffID")); // Finds the clinic staff associated with the appointment

                    // Retrieves the date and time of the Appointment
                    java.sql.Date sqlDate = resultSet.getDate("appointmentDate");
                    java.sql.Time sqlStart = resultSet.getTime("startTime");
                    java.sql.Time sqlEnd = resultSet.getTime("endTime");

                    if (patient == null || dentist == null
                            || sqlDate == null || sqlStart == null || sqlEnd == null) {
                        System.err.println("Skipping appointment " + appointmentID
                                + ": missing patient, dentist, date or time.");
                        continue; // skip the appointment
                    }

                    // Converts the AppointmentStatus String to an enum constant
                    AppointmentStatus appointmentStatus = AppointmentStatus.valueOf(
                            resultSet.getString("appointmentStatus").trim().toUpperCase());

                    // Add the appointment into our ArrayList of Appointment objects
                    appointments.add(new Appointment(appointmentID,
                            patient,
                            dentist,
                            staff,
                            sqlDate.toLocalDate(),
                            sqlStart.toLocalTime(),
                            sqlEnd.toLocalTime(),
                            appointmentStatus,
                            resultSet.getString("reasonForVisit"),
                            resultSet.getString("notes")));

                } catch (IllegalArgumentException | NullPointerException exception) {
                    // Bad data in one row (unknown status text, end before start, and so on)
                    System.err.println("Skipping appointment " + appointmentID + ": " + exception.getMessage());
                }
            }
        } finally {
            // Closes our database resources
            if (resultSet != null){
                resultSet.close();
            }
            if (psmt != null){
                psmt.close();
            }
            if (connection != null) {
                connection.close();
            }
        }

        return appointments;
    }

    // When we create a new appointment, this will save the new appointment we created as a row in the MySQL database
    // Returns the appointmentID that MySQL generated, or -1 if no ID came back
    public int insert(Appointment appointment) throws SQLException {

        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;

        // Each ? is filled in below, in order
        String query = "INSERT INTO appointment (patientID, dentistID, staffID, appointmentDate, " +
                "startTime, endTime, reasonForVisit, notes, appointmentStatus) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {

            connection = DatabaseConnection.getConnection();

            // RETURN_GENERATED_KEYS lets us read the new appointmentID that MySQL creates because of the AUTO_INCREMENT
            // that we set for appointmentID
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Sets each '?' in the query, in order, to the matching value of the appointment
            // setInt(), setNull(), setDate(), setTime(), SetString() are used to replace ? placeholders
            psmt.setInt(1, appointment.getPatient().getPersonID());
            psmt.setInt(2, appointment.getDentist().getPersonID());

            if (appointment.getStaff() == null){
                psmt.setNull(3, Types.INTEGER);  // no staff: store NULL in MySQL
            } else {
                psmt.setInt(3, appointment.getStaff().getPersonID());
            }

            psmt.setDate(4, java.sql.Date.valueOf(appointment.getAppointmentDate()));
            psmt.setTime(5, java.sql.Time.valueOf(appointment.getStartTime()));
            psmt.setTime(6, java.sql.Time.valueOf(appointment.getEndTime()));

            psmt.setString(7, appointment.getReasonForVisit());
            psmt.setString(8, appointment.getNotes());                 // null is fine here
            psmt.setString(9, appointment.getAppointmentStatus().name()); // SCHEDULED, COMPLETED or CANCELLED

            // Sends the query to MySQL and runs it, changing the data in the table
            // executeUpdate() is used for queries that changes data (INSERT, UPDATE, DELETE)
            psmt.executeUpdate();

            // Read the ID that MySQL generated
            resultSet = psmt.getGeneratedKeys();

            if (resultSet.next()){
                return resultSet.getInt(1); // returns the ID generated by MySQL
            }

            return -1; // no id is generated

        } finally {
            // Closes the database resources
            if (resultSet != null){
                resultSet.close();
            }

            if (psmt != null){
                psmt.close();
            }

            if (connection != null){
                connection.close();
            }
        }
    }

    // Removes one appointment from the MySQL database using its ID
    public void delete(int appointmentID) throws SQLException {

        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE appointment SET isArchived = TRUE where appointmentID = ?;";

        try {

            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Sets the '?' in the query to the ID of the appointment to remove
            psmt.setInt(1, appointmentID);

            // Runs the DELETE query
            psmt.executeUpdate();

        } finally {
            // Closes the database operations
            if (psmt != null) {
                psmt.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
    }

    // Changes the dentist, staff, date, time, status, and notes of one appointment in the MySQL database
    public void reschedule(Appointment appointment) throws SQLException {

        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE appointment SET dentistID = ?, staffID = ?, appointmentDate = ?, " +
                "startTime = ?, endTime = ?, notes = ?, appointmentStatus = ? WHERE appointmentID = ?";

        try {

            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            // Sets each '?' in the query, in order, to the matching value of the appointment
            psmt.setInt(1, appointment.getDentist().getPersonID());

            // Checks whether a clinic staff member is assigned to the appointment
            if (appointment.getStaff() == null) {
                // Sets the staffID column to NULL if no staff member is assigned
                psmt.setNull(2, Types.INTEGER);
            } else {
                // Retrieves the assigned staff member's ID and sets it as the second placeholder
                psmt.setInt(2, appointment.getStaff().getPersonID());
            }

            // Sets each ? placeholder in the query with their corresponding values
            psmt.setDate(3, java.sql.Date.valueOf(appointment.getAppointmentDate()));
            psmt.setTime(4, java.sql.Time.valueOf(appointment.getStartTime()));
            psmt.setTime(5, java.sql.Time.valueOf(appointment.getEndTime()));
            psmt.setString(6, appointment.getNotes());
            psmt.setString(7, appointment.getAppointmentStatus().name()); // .name() - returns the enum constant as a String
            psmt.setInt(8, appointment.getAppointmentID());

            // Executes the UPDATE query to save the appointment's new details in the database
            psmt.executeUpdate();

        } finally {
            // Close the database resources
            if (psmt != null) {
                psmt.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
    }

    // --- HELPER METHODS ---

    // Finds and returns a patient
    public Patient findPatient(ArrayList<Patient> patients, int patientID){

        for (Patient patient : patients){
            if (patient.getPersonID() == patientID) {
                return patient;
            }
        }
        return null;
    }

    // Finds and returns a dentist
    public Dentist findDentist(ArrayList<Dentist> dentists, int dentistID){

        for (Dentist dentist : dentists){
            if (dentist.getPersonID() == dentistID) {
                return dentist;
            }
        }
        return null;
    }

    // Finds and returns a clinic staff
    public ClinicStaff findStaff(ArrayList<ClinicStaff> staffs, int staffID){

        for (ClinicStaff staff : staffs){
            if (staff.getPersonID() == staffID) {
                return staff;
            }
        }
        return null;
    }
}