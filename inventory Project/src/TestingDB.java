
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
class TestingDB{

    private static final String URL = "jdbc:mysql://localhost:3306/student";
    private static final String USER ="root";
    private static final String PASS="Vetri@2007";
    public static void main(String[] args) {
        try {
            Connection con =getConnection();
            

            if(con!=null){
                System.out.println("Connected To MySQL Successfully");
            }
            else{
                System.out.println("Connection failed:");
            }
        } catch (Exception e) {
            System.out.println("Connection failed: "+e.getMessage());
        }
    }
    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL,USER,PASS);
    }
    }
