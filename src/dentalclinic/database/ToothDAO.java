package dentalclinic.database;

import java.sql.*;

public class ToothDAO {

    public void getAllTeeth(){
        String query = "SELECT * FROM tooth";

        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;


        // Risky code that might throw an exception
        try {
            // Connects my java program to the database using the following credentials and saves that inside connection variable
            connection = DriverManager.getConnection(url, username, password);

            // Validates, parses the query and prepares it before we execute it
            preparedStatement = connection.prepareStatement(query); // Takes my SQL query and prepares to run it over to connection
            resultSet = preparedStatement.executeQuery(); // Runs the query and puts the returned rows inside my result set

            while (resultSet.next()){
                int toothID = resultSet.getInt("toothID");
                int toothNumber = resultSet.getInt("toothNumber");
                String toothCondition = resultSet.getString("toothCondition");
                String toothType = resultSet.getString("toothType");
                String notes = resultSet.getString("notes");
            }
        } catch (SQLException e){
            e.printStackTrace();
        } finally {
            if (resultSet != null){
                try {
                    resultSet.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            if (preparedStatement != null){
                try {
                    preparedStatement.close();
                } catch (SQLException e){
                    e.printStackTrace();
                }
            }

            if (connection != null){
                try {
                    connection.close();
                } catch (SQLException e){
                    e.printStackTrace();
                }
            }
        }
    }


}
