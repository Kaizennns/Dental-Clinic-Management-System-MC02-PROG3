package dentalclinic.database;

import dentalclinic.database.DatabaseConnection;
import dentalclinic.model.actors.Dentist;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DentistDAO {

    public int insert(Dentist dentist) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet resultSet = null;
        int generatedID = -1;

        String query = "INSERT INTO dentist (" +
                "first_name, middle_name, last_name, contact_number, email, " +
                "dateOfBirth, sex, licenseNumber, specialization" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            psmt.setString(1, dentist.getFirstName());
            psmt.setString(2, dentist.getMiddleName());
            psmt.setString(3, dentist.getLastName());
            psmt.setString(4, dentist.getContactNumber());
            psmt.setString(5, dentist.getEmail());

            if (dentist.getDateOfBirth() != null) {
                psmt.setDate(6, java.sql.Date.valueOf(dentist.getDateOfBirth()));
            } else {
                psmt.setNull(6, java.sql.Types.DATE);
            }

            psmt.setString(7, dentist.getSex());
            psmt.setString(8, dentist.getLicenseNumber());
            psmt.setString(9, dentist.getSpecialization());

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

    public ArrayList<Dentist> getAllDentists() throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        ArrayList<Dentist> list = new ArrayList<>();

        String query = "SELECT * FROM dentist ORDER BY last_name, first_name;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            rs = psmt.executeQuery();

            while (rs.next()) {
                java.sql.Date sqlDob = rs.getDate("dateOfBirth");
                LocalDate dob = (sqlDob != null) ? sqlDob.toLocalDate() : null;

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
                list.add(d);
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

    public Dentist getDentistById(int dentistID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;
        ResultSet rs = null;
        Dentist dentist = null;

        String query = "SELECT * FROM dentist WHERE dentistID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, dentistID);
            rs = psmt.executeQuery();

            if (rs.next()) {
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

    public boolean update(Dentist dentist) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "UPDATE dentist SET " +
                "first_name = ?, middle_name = ?, last_name = ?, contact_number = ?, " +
                "email = ?, dateOfBirth = ?, sex = ?, licenseNumber = ?, specialization = ? " +
                "WHERE dentistID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);

            psmt.setString(1, dentist.getFirstName());
            psmt.setString(2, dentist.getMiddleName());
            psmt.setString(3, dentist.getLastName());
            psmt.setString(4, dentist.getContactNumber());
            psmt.setString(5, dentist.getEmail());

            if (dentist.getDateOfBirth() != null) {
                psmt.setDate(6, java.sql.Date.valueOf(dentist.getDateOfBirth()));
            } else {
                psmt.setNull(6, java.sql.Types.DATE);
            }

            psmt.setString(7, dentist.getSex());
            psmt.setString(8, dentist.getLicenseNumber());
            psmt.setString(9, dentist.getSpecialization());
            psmt.setInt(10, dentist.getPersonID());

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

    public boolean delete(int dentistID) throws SQLException {
        Connection connection = null;
        PreparedStatement psmt = null;

        String query = "DELETE FROM dentist WHERE dentistID = ?;";

        try {
            connection = DatabaseConnection.getConnection();
            psmt = connection.prepareStatement(query);
            psmt.setInt(1, dentistID);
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