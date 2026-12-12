package dentalclinic.database;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.Tooth;
import dentalclinic.model.history.MedicalHistory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class PatientDAO {

    // Returns an ArrayList of Patient objects retrieved from the MySQL patient table
    public ArrayList<Patient> getAllPatients() throws SQLException {

        // Holds every row we load
        ArrayList<Patient> patients = new ArrayList<>();
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;

        // The SELECT query that retrieves the rows we need from the MySQL database
        String query = "SELECT p.*, " +
                "m.medicalHistoryID, m.familyMedicalHistory, m.isSmoking, " +
                "m.isDrinkingAlcohol, m.isPregnant, m.isNursing, m.isTakingBirthControl, " +
                "m.additionalNotes " +
                "FROM patient p " +
                "LEFT JOIN medicalhistory m ON p.patientID = m.patientID " +
                "WHERE p.isArchived = FALSE;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // executeQuery() runs the SELECT and gives back the rows it found
            resultSet = psmt.executeQuery();

            // Goes through the rows of the ResultSet one by one until there are no more rows
            while (resultSet.next()) {

                int patientID = resultSet.getInt("patientID");
                String firstName = resultSet.getString("first_name");
                String middleName = resultSet.getString("middle_name");
                String lastName = resultSet.getString("last_name");
                String sex = resultSet.getString("sex");
                String contactNumber = resultSet.getString("contact_number");
                String email = resultSet.getString("email");

                // The date can be NULL in MySQL, so we check it first before changing it to a LocalDate
                java.sql.Date sqlDob = resultSet.getDate("dateOfBirth");
                LocalDate dateOfBirth = (sqlDob != null) ? sqlDob.toLocalDate() : null;

                String occupation = resultSet.getString("occupation");
                String address = resultSet.getString("address");
                String city = resultSet.getString("city");
                String province = resultSet.getString("province");
                String zipCode = resultSet.getString("zip_code");
                String bloodType = resultSet.getString("bloodType");
                String emergencyContactName = resultSet.getString("emergencyContactName");
                String emergencyContactNumber = resultSet.getString("emergencyContactNumber");
                double discountRate = resultSet.getDouble("discountRate");

                // Read columns from medicalhistory table (via LEFT JOIN)
                int medicalHistoryID = resultSet.getInt("medicalHistoryID");
                String familyMedicalHistory = resultSet.getString("familyMedicalHistory");
                boolean isSmoking = resultSet.getBoolean("isSmoking");
                boolean isDrinkingAlcohol = resultSet.getBoolean("isDrinkingAlcohol");
                boolean isPregnant = resultSet.getBoolean("isPregnant");
                boolean isNursing = resultSet.getBoolean("isNursing");
                boolean isTakingBirthControl = resultSet.getBoolean("isTakingBirthControl");
                String additionalNotes = resultSet.getString("additionalNotes");

                // Instantiate Patient (which initializes MedicalHistory and the 32 teeth)
                Patient patient = new Patient(
                        patientID,
                        firstName,
                        middleName,
                        lastName,
                        contactNumber,
                        email,
                        dateOfBirth,
                        sex,
                        address,
                        city,
                        province,
                        zipCode,
                        occupation,
                        bloodType,
                        emergencyContactName,
                        emergencyContactNumber,
                        medicalHistoryID,
                        familyMedicalHistory,
                        isSmoking,
                        isDrinkingAlcohol,
                        isPregnant,
                        isNursing,
                        isTakingBirthControl,
                        additionalNotes,
                        discountRate
                );

                patients.add(patient);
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

        return patients;
    }

    public int insert(Patient patient) throws SQLException {

        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedPatientID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO patient (" +
                "first_name, middle_name, last_name, sex, contact_number, email, " +
                "dateOfBirth, occupation, address, city, province, zip_code, " +
                "bloodType, emergencyContactName, emergencyContactNumber, discountRate" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            bindPatientFields(psmt, patient);

            int affectedRows = psmt.executeUpdate();
            if (affectedRows > 0) {
                resultSet = psmt.getGeneratedKeys(); // Asks MySQL for the auto-generated ID of the row
                if (resultSet.next()) { // Moves to the first row of that result
                    generatedPatientID = resultSet.getInt(1);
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

        return generatedPatientID;
    }

    // Saves the medical history of one patient as a row in the medicalhistory table
    // Returns the ID that MySQL generated, or -1 if no ID came back
    public int insertMedicalHistory(int patientID, MedicalHistory history) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedHistoryID = -1;

        // Each ? is filled in below, in order
        String query = "INSERT INTO medicalhistory (" +
                "patientID, familyMedicalHistory, isSmoking, isDrinkingAlcohol, isPregnant, " +
                "isNursing, isTakingBirthControl, additionalNotes" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            // Inserts the actual values into the (?) marks in our SQL INSERT statement
            psmt.setInt(1, patientID);
            psmt.setString(2, history != null ? history.getFamilyMedicalHistory() : "");
            psmt.setBoolean(3, history != null && history.getSmokingStatus());
            psmt.setBoolean(4, history != null && history.getAlcoholUse());
            psmt.setBoolean(5, history != null && history.getIsPregnant());
            psmt.setBoolean(6, history != null && history.getIsNursing());
            psmt.setBoolean(7, history != null && history.getIsTakingBirthControl());
            psmt.setString(8, history != null ? history.getAdditionalNotes() : "");

            int affectedRows = psmt.executeUpdate();
            if (affectedRows > 0) {
                resultSet = psmt.getGeneratedKeys(); // Asks MySQL for the auto-generated ID of the row
                if (resultSet.next()) { // Moves to the first row of that result
                    generatedHistoryID = resultSet.getInt(1);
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

        return generatedHistoryID;
    }

    // Updates the patient and the medical history in ONE transaction:
    // either both are saved, or neither is.
    public boolean update(Patient patient) throws SQLException {

        String updatePatientSql = "UPDATE patient SET " +
                "first_name = ?, middle_name = ?, last_name = ?, sex = ?, " +
                "contact_number = ?, email = ?, dateOfBirth = ?, occupation = ?, " +
                "address = ?, city = ?, province = ?, zip_code = ?, " +
                "bloodType = ?, emergencyContactName = ?, emergencyContactNumber = ?, " +
                "discountRate = ? " +
                "WHERE patientID = ?;";

        String updateHistorySql = "UPDATE medicalhistory SET " +
                "familyMedicalHistory = ?, isSmoking = ?, isDrinkingAlcohol = ?, isPregnant = ?, " +
                "isNursing = ?, isTakingBirthControl = ?, additionalNotes = ? " +
                "WHERE patientID = ?;";

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false); // starts a transaction: nothing is saved until we commit
            try {
                boolean patientUpdated;

                try (PreparedStatement psmt = connection.prepareStatement(updatePatientSql)) {
                    bindPatientFields(psmt, patient);
                    psmt.setInt(17, patient.getPersonID());
                    patientUpdated = psmt.executeUpdate() > 0;
                }

                MedicalHistory history = patient.getMedicalHistory();
                if (history != null) {
                    try (PreparedStatement psmt = connection.prepareStatement(updateHistorySql)) {
                        // Assigns the new values to each (?) mark in our SQL UPDATE query
                        psmt.setString(1, history.getFamilyMedicalHistory());
                        psmt.setBoolean(2, history.getSmokingStatus());
                        psmt.setBoolean(3, history.getAlcoholUse());
                        psmt.setBoolean(4, history.getIsPregnant());
                        psmt.setBoolean(5, history.getIsNursing());
                        psmt.setBoolean(6, history.getIsTakingBirthControl());
                        psmt.setString(7, history.getAdditionalNotes());
                        psmt.setInt(8, patient.getPersonID());
                        // executeUpdate() runs the query that changes the data in the table
                        psmt.executeUpdate();
                    }
                }

                connection.commit(); // everything worked, so save all the changes
                return patientUpdated;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback(); // something failed, so undo all the changes
                throw exception;
            }
        }
    }

    // Saves a NEW patient, their medical history and their 32 teeth in ONE transaction.
    // Returns the new patientID. If anything fails, nothing is saved.
    public int insertWithHistory(Patient patient) throws SQLException {

        String patientSql = "INSERT INTO patient (" +
                "first_name, middle_name, last_name, sex, contact_number, email, " +
                "dateOfBirth, occupation, address, city, province, zip_code, " +
                "bloodType, emergencyContactName, emergencyContactNumber, discountRate" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        String historySql = "INSERT INTO medicalhistory (" +
                "patientID, familyMedicalHistory, isSmoking, isDrinkingAlcohol, isPregnant, " +
                "isNursing, isTakingBirthControl, additionalNotes" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?);";

        String toothSql = "INSERT INTO tooth (" +
                "patientID, toothNumber, toothType, toothCondition, notes" +
                ") VALUES (?, ?, ?, ?, ?);";

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false); // starts a transaction: nothing is saved until we commit
            try {
                int patientID;

                // RETURN_GENERATED_KEYS lets us read the new ID that MySQL creates because of AUTO_INCREMENT
                try (PreparedStatement psmt = connection.prepareStatement(patientSql, Statement.RETURN_GENERATED_KEYS)) {
                    bindPatientFields(psmt, patient);
                    // executeUpdate() runs the query that changes the data in the table
                    psmt.executeUpdate();

                    try (ResultSet keys = psmt.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No patientID was generated.");
                        }
                        patientID = keys.getInt(1);
                    }
                }

                MedicalHistory history = patient.getMedicalHistory();
                try (PreparedStatement psmt = connection.prepareStatement(historySql)) {
                    // Inserts the actual values into the (?) marks in our SQL INSERT statement
                    psmt.setInt(1, patientID);
                    psmt.setString(2, history != null ? history.getFamilyMedicalHistory() : "");
                    psmt.setBoolean(3, history != null && history.getSmokingStatus());
                    psmt.setBoolean(4, history != null && history.getAlcoholUse());
                    psmt.setBoolean(5, history != null && history.getIsPregnant());
                    psmt.setBoolean(6, history != null && history.getIsNursing());
                    psmt.setBoolean(7, history != null && history.getIsTakingBirthControl());
                    psmt.setString(8, history != null ? history.getAdditionalNotes() : "");
                    psmt.executeUpdate();
                }

                try (PreparedStatement psmt = connection.prepareStatement(toothSql)) {
                    for (Tooth tooth : patient.getTeeth()) {
                        psmt.setInt(1, patientID);
                        psmt.setInt(2, tooth.getToothNumber());
                        psmt.setString(3, tooth.getToothType().name());
                        psmt.setString(4, tooth.getToothCondition().name());
                        psmt.setString(5, tooth.getNotes());
                        psmt.addBatch(); // queues this row so all rows are sent together
                    }
                    psmt.executeBatch(); // sends all the queued rows to MySQL at once
                }

                connection.commit(); // everything worked, so save all the changes
                return patientID;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback(); // something failed, so undo all the changes
                throw exception;
            }
        }
    }

    // Referential integrity helper: true if the patient is referenced by an appointment,
    // dental record or invoice. Call this BEFORE delete() so the UI can warn the user
    // instead of showing a raw foreign-key error.
    public boolean hasLinkedRecords(int patientID) throws SQLException {
        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM appointment  WHERE patientID = ? AND isArchived = FALSE) + " +
                "(SELECT COUNT(*) FROM dentalrecord WHERE patientID = ? AND isArchived = FALSE) + " +
                "(SELECT COUNT(*) FROM invoice      WHERE patientID = ? AND isArchived = FALSE) AS total";

        // try-with-resources closes the connection and statement for us, so no finally block is needed
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(sql)) {
            // Sets the (?) mark in the query to the value we are searching for
            psmt.setInt(1, patientID);
            psmt.setInt(2, patientID);
            psmt.setInt(3, patientID);
            // Runs the SELECT and goes through the rows it gives back
            try (ResultSet resultSet = psmt.executeQuery()) {
                return resultSet.next() && resultSet.getInt("total") > 0;
            }
        }
    }

    // Shared by insert, insertWithHistory, and update: parameters 1 to 16 are identical
    private void bindPatientFields(PreparedStatement psmt, Patient patient) throws SQLException {
        // Fills the (?) marks 1 to 16 with the values of the patient, in the same order as the queries
        psmt.setString(1, patient.getFirstName());
        psmt.setString(2, patient.getMiddleName());
        psmt.setString(3, patient.getLastName());
        psmt.setString(4, patient.getSex());
        psmt.setString(5, patient.getContactNumber());
        psmt.setString(6, patient.getEmail());

        if (patient.getDateOfBirth() != null) {
            psmt.setDate(7, java.sql.Date.valueOf(patient.getDateOfBirth()));
        } else {
            psmt.setNull(7, Types.DATE); // no value, so MySQL stores NULL
        }

        psmt.setString(8, patient.getOccupation());
        psmt.setString(9, patient.getAddress());
        psmt.setString(10, patient.getCity());
        psmt.setString(11, patient.getProvince());
        psmt.setString(12, patient.getZipCode());
        psmt.setString(13, patient.getBloodType());
        psmt.setString(14, patient.getEmergencyContactName());
        psmt.setString(15, patient.getEmergencyContactNumber());
        psmt.setDouble(16, patient.getDiscountRate());
    }

    // Removes one patient from the MySQL database using the patientID
    // Returns true if a row was removed
    public boolean delete(int patientID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        // The ? is filled in below with the ID of the row to remove
        String query = "UPDATE patient SET isArchived = TRUE WHERE patientID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            // Sets the (?) mark in the query to the ID of the row to remove
            psmt.setInt(1, patientID);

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