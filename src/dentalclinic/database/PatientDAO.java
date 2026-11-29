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

        ArrayList<Patient> patients = new ArrayList<>();
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;

        String query = "SELECT p.*, " +
                "m.medicalHistoryID, m.familyMedicalHistory, m.isSmoking, " +
                "m.isDrinkingAlcohol, m.isPregnant, m.isNursing, m.isTakingBirthControl, " +
                "m.additionalNotes " +
                "FROM patient p " +
                "LEFT JOIN medicalhistory m ON p.patientID = m.patientID;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            resultSet = psmt.executeQuery();

            while (resultSet.next()) {

                int patientID = resultSet.getInt("patientID");
                String firstName = resultSet.getString("first_name");
                String middleName = resultSet.getString("middle_name");
                String lastName = resultSet.getString("last_name");
                String sex = resultSet.getString("sex");
                String contactNumber = resultSet.getString("contact_number");
                String email = resultSet.getString("email");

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

                // Read columns from medicalhistory table (via LEFT JOIN)
                int medicalHistoryID = resultSet.getInt("medicalHistoryID");
                String familyMedicalHistory = resultSet.getString("familyMedicalHistory");
                boolean isSmoking = resultSet.getBoolean("isSmoking");
                boolean isDrinkingAlcohol = resultSet.getBoolean("isDrinkingAlcohol");
                boolean isPregnant = resultSet.getBoolean("isPregnant");
                boolean isNursing = resultSet.getBoolean("isNursing");
                boolean isTakingBirthControl = resultSet.getBoolean("isTakingBirthControl");
                String additionalNotes = resultSet.getString("additionalNotes");

                // Instantiate Patient (which also creates MedicalHistory inside its constructor)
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
                        additionalNotes
                );

                patients.add(patient);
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

        return patients;
    }

    // Prefer insertWithHistory(): calling insert() and insertMedicalHistory() separately is not atomic.
    @Deprecated
    public int insert(Patient patient) throws SQLException {

        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedPatientID = -1;

        String query = "INSERT INTO patient (" +
                "first_name, middle_name, last_name, sex, contact_number, email, " +
                "dateOfBirth, occupation, address, city, province, zip_code, " +
                "bloodType, emergencyContactName, emergencyContactNumber" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setString(1, patient.getFirstName());
            psmt.setString(2, patient.getMiddleName());
            psmt.setString(3, patient.getLastName());
            psmt.setString(4, patient.getSex());
            psmt.setString(5, patient.getContactNumber());
            psmt.setString(6, patient.getEmail());

            if (patient.getDateOfBirth() != null) {
                psmt.setDate(7, java.sql.Date.valueOf(patient.getDateOfBirth()));
            } else {
                psmt.setNull(7, java.sql.Types.DATE);
            }

            psmt.setString(8, patient.getOccupation());
            psmt.setString(9, patient.getAddress());
            psmt.setString(10, patient.getCity());
            psmt.setString(11, patient.getProvince());
            psmt.setString(12, patient.getZipCode());
            psmt.setString(13, patient.getBloodType());
            psmt.setString(14, patient.getEmergencyContactName());
            psmt.setString(15, patient.getEmergencyContactNumber());

            int affectedRows = psmt.executeUpdate();
            if (affectedRows > 0) {
                resultSet = psmt.getGeneratedKeys();
                if (resultSet.next()) {
                    generatedPatientID = resultSet.getInt(1);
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

        return generatedPatientID;
    }

    public int insertMedicalHistory(int patientID, MedicalHistory history) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedHistoryID = -1;

        String query = "INSERT INTO medicalhistory (" +
                "patientID, familyMedicalHistory, isSmoking, isDrinkingAlcohol, isPregnant, " +
                "isNursing, isTakingBirthControl, additionalNotes" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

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
                resultSet = psmt.getGeneratedKeys();
                if (resultSet.next()) {
                    generatedHistoryID = resultSet.getInt(1);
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

        return generatedHistoryID;
    }

    // Updates the patient and the medical history in ONE transaction:
    // either both are saved, or neither is.
    public boolean update(Patient patient) throws SQLException {

        String updatePatientSql = "UPDATE patient SET " +
                "first_name = ?, middle_name = ?, last_name = ?, sex = ?, " +
                "contact_number = ?, email = ?, dateOfBirth = ?, occupation = ?, " +
                "address = ?, city = ?, province = ?, zip_code = ?, " +
                "bloodType = ?, emergencyContactName = ?, emergencyContactNumber = ? " +
                "WHERE patientID = ?;";

        String updateHistorySql = "UPDATE medicalhistory SET " +
                "familyMedicalHistory = ?, isSmoking = ?, isDrinkingAlcohol = ?, isPregnant = ?, " +
                "isNursing = ?, isTakingBirthControl = ?, additionalNotes = ? " +
                "WHERE patientID = ?;";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);   // start the transaction
            try {
                boolean patientUpdated;

                try (PreparedStatement psmt = connection.prepareStatement(updatePatientSql)) {
                    bindPatientFields(psmt, patient);
                    psmt.setInt(16, patient.getPersonID());
                    patientUpdated = psmt.executeUpdate() > 0;
                }

                MedicalHistory history = patient.getMedicalHistory();
                if (history != null) {
                    try (PreparedStatement psmt = connection.prepareStatement(updateHistorySql)) {
                        psmt.setString(1, history.getFamilyMedicalHistory());
                        psmt.setBoolean(2, history.getSmokingStatus());
                        psmt.setBoolean(3, history.getAlcoholUse());
                        psmt.setBoolean(4, history.getIsPregnant());
                        psmt.setBoolean(5, history.getIsNursing());
                        psmt.setBoolean(6, history.getIsTakingBirthControl());
                        psmt.setString(7, history.getAdditionalNotes());
                        psmt.setInt(8, patient.getPersonID());
                        psmt.executeUpdate();
                    }
                }

                connection.commit();           // both succeeded
                return patientUpdated;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();         // undo everything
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
                "bloodType, emergencyContactName, emergencyContactNumber" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        String historySql = "INSERT INTO medicalhistory (" +
                "patientID, familyMedicalHistory, isSmoking, isDrinkingAlcohol, isPregnant, " +
                "isNursing, isTakingBirthControl, additionalNotes" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?);";

        String toothSql = "INSERT INTO tooth (" +
                "patientID, toothNumber, toothType, toothCondition, notes" +
                ") VALUES (?, ?, ?, ?, ?);";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);   // start the transaction
            try {
                int patientID;

                try (PreparedStatement psmt = connection.prepareStatement(patientSql, Statement.RETURN_GENERATED_KEYS)) {
                    bindPatientFields(psmt, patient);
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
                        psmt.addBatch();
                    }
                    psmt.executeBatch();
                }

                connection.commit();           // everything succeeded
                return patientID;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();         // undo everything
                throw exception;
            }
        }
    }

    // Referential integrity helper: true if the patient is referenced by an appointment,
    // dental record or invoice. Call this BEFORE delete() so the UI can warn the user
    // instead of showing a raw foreign-key error.
    public boolean hasLinkedRecords(int patientID) throws SQLException {
        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM appointment  WHERE patientID = ?) + " +
                "(SELECT COUNT(*) FROM dentalrecord WHERE patientID = ?) + " +
                "(SELECT COUNT(*) FROM invoice      WHERE patientID = ?) AS total";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement psmt = connection.prepareStatement(sql)) {
            psmt.setInt(1, patientID);
            psmt.setInt(2, patientID);
            psmt.setInt(3, patientID);
            try (ResultSet resultSet = psmt.executeQuery()) {
                return resultSet.next() && resultSet.getInt("total") > 0;
            }
        }
    }

    // Shared by insertWithHistory and update: parameters 1 to 15 are the same in both statements
    private void bindPatientFields(PreparedStatement psmt, Patient patient) throws SQLException {
        psmt.setString(1, patient.getFirstName());
        psmt.setString(2, patient.getMiddleName());
        psmt.setString(3, patient.getLastName());
        psmt.setString(4, patient.getSex());
        psmt.setString(5, patient.getContactNumber());
        psmt.setString(6, patient.getEmail());

        if (patient.getDateOfBirth() != null) {
            psmt.setDate(7, java.sql.Date.valueOf(patient.getDateOfBirth()));
        } else {
            psmt.setNull(7, Types.DATE);
        }

        psmt.setString(8, patient.getOccupation());
        psmt.setString(9, patient.getAddress());
        psmt.setString(10, patient.getCity());
        psmt.setString(11, patient.getProvince());
        psmt.setString(12, patient.getZipCode());
        psmt.setString(13, patient.getBloodType());
        psmt.setString(14, patient.getEmergencyContactName());
        psmt.setString(15, patient.getEmergencyContactNumber());
    }

    public boolean delete(int patientID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM patient WHERE patientID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, patientID);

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