
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import com.mysql.cj.protocol.Resultset;

class Products{
    static Scanner sc = new Scanner(System.in);
 
    private static final String URL = "jdbc:mysql://localhost:3306/product";
    private static final String USER ="root";
    private static final String PASS="Vetri@2007";
    public static void main(String[] args) {
        
        try {
            Connection con =getConnection();
            
         
            if(con!=null){
            
                while(true){
	            System.out.println("Welcome to Inventory Management System...");
	            System.out.println("Enter the below option number...");
	            System.out.println("1 -> Add Product");
	            System.out.println("2 -> View All Products");
	            System.out.println("3 -> Search Product");
	            System.out.println("4 -> Update Product ");
	            System.out.println("5 -> Purchase Stock");
	            System.out.println("6 -> Sell Stock (Decrease Quantity)");
                System.out.println("7 -> Low Stock Report");
                System.out.println("8 -> Inventory Value Report");
                System.out.println("9 -> Delete Product");
                System.out.println("10 -> Exit");
                
                
	            int option = sc.nextInt();

	            switch (option) {
	                case 1:
                       
                        System.out.println("Enter the Product Name :");
                        String name=sc.next();
                        System.out.println("Enter the Category:");
                        String category=sc.next();
                        System.out.println("Enter the Price:");
                        int price=sc.nextInt();
                        System.out.println("Enter the Quantity:");
                        int quantity=sc.nextInt();
                        
	                    addproduct(con,name,category,price,quantity);
	                    break;
	                case 2:
                        

	                    viewproduct(con);
	                    break;
	                case 3:
                       System.out.println("Enter the id you wants to Search");
                       int id=sc.nextInt();
                       searchproduct(con,id);
	                    break;
	                    
	                case 4:
                        System.out.println("Enter the Id:");
                         id=sc.nextInt();
                         System.out.println("Enter the new id:");
                         int newId=sc.nextInt();
                         System.out.println("Enter the New Name:");
                         name=sc.next();
                        System.out.println("Enter the New Price");
                        price=sc.nextInt();
                        System.out.println("Enter the New Category");
                        category=sc.next();
                        System.out.println("Enter the New Quantity");
                        quantity=sc.nextInt();
	                    updateproduct(con,id,newId,name,price,category,quantity);
	                    break;
	                case 5:
                        System.out.println("Enter the id:");
                        id=sc.nextInt();
                        System.out.println("ENter the Quantity to purchase:");
                        int IncreaseQuantity=sc.nextInt();
                         
	                     purchaseStock(con,IncreaseQuantity,id);
                         break;
                    case 6:
                        System.out.println("Enter the id:");
                        id=sc.nextInt();
                        System.out.println("Enter the Quantity to Sell:");
                        int DecreaseQuantity=sc.nextInt();
                        sellStock(con,id,DecreaseQuantity);
                        break;
                    case 7:
                        System.out.println("Enter the Threshold:");
                        int th=sc.nextInt();

                         LowStockReport(con,th);
                         break;
                    case 8:
                        InventoryValueReport(con);
                        break;
                    case 9:
                        System.out.println("Enter the ID:");
                        id=sc.nextInt();
                        DeleteProduct(con,id);
                        break;

	                case 10:
	                    System.exit(0);
	                default:
	                    System.out.println("Invalid Choice try again...");
	                    break;
	            }
	        }
            }
            
        } catch (Exception e) {
            System.out.println("Connection failed: "+e.getMessage());
        }
    }

    public static void LowStockReport(Connection con, int th) {
           String sql1="select*from products where quantity<=?";
        try(PreparedStatement ps1=con.prepareStatement(sql1);
           ){
           
            ps1.setInt(1, th);
            ResultSet rs=ps1.executeQuery();
             
            int id=0;
            String name="";
            String category="";
            int price=0;
            int quantity=0;
            
            int rows1=0;
            while(rs.next()){
                 id=rs.getInt("id");
                 name=rs.getString("name");
                 category=rs.getString("category");
                 price=rs.getInt("price");
                 quantity=rs.getInt("quantity");

                 System.out.println(
                    id+" | "+
                    name+" | "+
                    category+" | "+
                    price+" | "+
                    quantity+"\n"
                );
                rows1+=ps1.executeUpdate();       
            }

            System.out.println("Rows Affected : "+rows1);
            
            System.out.println("low stock report generated successfully");
               
        }
        catch(Exception e){
        }
    }
    public static void InventoryValueReport(Connection con) {
       String sql1="select price,quantity from products";
       
       try(PreparedStatement ps1=con.prepareStatement(sql1)){

        int quantity=0;
        int price=0;
        ResultSet rs=ps1.executeQuery();
        int total=0;
        while(rs.next()){
           quantity=rs.getInt("quantity");
           price =rs.getInt("price");
           total+=price*quantity;

        }
        System.out.println("Total Inventory Value: "+total);

       }
       catch(Exception e){

       }
    }

    public static void purchaseStock(Connection con, int increaseQuantity,int id) throws SQLException {
        String sql1="update products set quantity=? where id=?";
        String sql2="select quantity from products where id=?";

        try (PreparedStatement ps1=con.prepareStatement(sql1);
             PreparedStatement ps2=con.prepareStatement(sql2)){

                ps2.setInt(1,id);
                int quantity=0;
                ResultSet rs=ps2.executeQuery();
                int rows=0;
                while(rs.next()){
                    quantity=rs.getInt("quantity");
                    quantity=quantity+increaseQuantity;
                    ps1.setInt(1,quantity);
                    ps1.setInt(2,id);
                    rows=ps1.executeUpdate();
                }
                System.out.println("Purchase Successfully");
                System.out.println("Rows Affected: "+rows);

                System.out.println("Available After Purchase: "+quantity);


                
            
        } catch (Exception e) {
        }
       
    }

    public static void sellStock(Connection con, int id3, int decreaseQuantity) throws SQLException{

        String sql="update products set quantity=? where id=?";
        String sql1="select quantity from products where id=?";

        try(PreparedStatement ps=con.prepareStatement(sql); 
            PreparedStatement ps1=con.prepareStatement(sql1)) {
                ps1.setInt(1,id3);
                ResultSet rs=ps1.executeQuery();
                int rows=0;
                int quantity=0;
                while(rs.next()){
                     quantity=rs.getInt("quantity");
                    if(quantity>=decreaseQuantity){
                        System.out.println("stock is Available");
                         quantity=quantity-decreaseQuantity;
                         ps.setInt(1,quantity);
                         ps.setInt(2,id3);
                          rows= ps.executeUpdate();
                    }
                    else{
                         System.out.println("Insufficient stock. Available: "+quantity);
                    }
                   
                    System.out.println("Rows Affected: "+rows);
                    

                }


              System.out.println("Sold: "+(decreaseQuantity)+"\n"+"Available: "+quantity);

        }
        catch(Exception e){

        }
        
    }


    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL,USER,PASS);
    }
    public static void addproduct(Connection con, String name, String category, int price, int quantity) {
        String sql="insert into products (name,category,price,quantity) values(?,?,?,?)";
        
        try(PreparedStatement ps=con.prepareStatement(sql)){

            ps.setString(1,name);
            ps.setString(2,category );
            ps.setInt(3, price);
            ps.setInt(4,quantity);

            int row=ps.executeUpdate();
            System.out.println("Rows Affected: "+row);

        }
        catch(Exception e){
            System.out.println(e);
        }
    }
     public  static void viewproduct(Connection con) throws SQLException{

        String sql="select*from products ";

        try(PreparedStatement ps=con.prepareStatement(sql))
        {
            ResultSet rs=ps.executeQuery();
            System.out.println("Product details");
            while(rs.next()){
                System.out.println(
                    rs.getInt("id")+" | "+
                    rs.getString("name")+" | "+
                    rs.getString("category")+" | "+
                    rs.getInt("price")+" | "+
                    rs.getInt("quantity")+"\n"
                );
            }

        }
    }
          public static void updateproduct(Connection con, int id, int newId, String name, int price, String category, int quantity) throws SQLException{

            String sql="update products set name=?, price=?, category=?, quantity=? where id=?";
            try (PreparedStatement ps=con.prepareStatement(sql)){
                
                ps.setString(1, name);
                ps.setInt(2, price);
                ps.setString(3, category);
                ps.setInt(4, quantity);
                ps.setInt(5, id);

                int row=ps.executeUpdate();
                System.out.println("Updated product with ID: "+id);
                System.out.println("Rows Affected:"+row);

            } catch (Exception e) {
                
            }

    }
    public static void DeleteProduct(Connection con, int id) {
        
        
        String sql="delete  from products where id=? and quantity=0";
        
        try(PreparedStatement ps=con.prepareStatement(sql))
        {
           ps.setInt(1, id);
           int rows=ps.executeUpdate();
            System.out.println("Affected rows :"+ rows);
           if(rows>0){
              System.out.println(id+" is successfully deleted based on the quantity which have 0.");
           }
           else{
             System.out.println("Cannot delete. Stock available.");
           }
           
            
        } 
        catch (Exception e) {
        }

    }
    private static void searchproduct(Connection con, int id2) {
        
        String sql="select* from products where id=?";
        
        try (PreparedStatement ps=con.prepareStatement(sql)) {

            boolean flag=false;
            ps.setInt(1,id2);
            ResultSet rs=ps.executeQuery();

            while(rs.next()){
                System.out.println(id2+" is Found");
                    System.out.println(
                        rs.getInt("id")+" | "+
                        rs.getString("name")+" | "+
                        rs.getString("category")+" | "+
                        rs.getInt("price")+" | "+
                        rs.getInt("quantity")+"\n"
                    );
                flag=true;
            }
            if(!flag){
                System.out.println("Not Found");
            }
            

            
        } catch (Exception e) {
        }
    }

}
    