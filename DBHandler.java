import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBHandler {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/TechStoreDB";
    private static final String USER = "root";       
    private static final String PASS = "Vansh11%";   

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    public User registerUser(String name) {
        String query = "INSERT INTO users (name) VALUES (?)";
        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return new User(rs.getInt(1), name);
            }
        } catch (SQLException e) {
            System.err.println("Database Connection Failed! Check if MySQL is running.");
            e.printStackTrace();
        }
        return null;
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM products";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                products.add(new Product(
                    rs.getInt("id"), 
                    rs.getString("name"), 
                    rs.getDouble("price"),
                    rs.getString("image_path") 
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public boolean processCheckout(User user, List<CartItem> cart, double total) {
        String orderQuery = "INSERT INTO orders (user_id, total_amount) VALUES (?, ?)";
        String itemQuery = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false); // Begin Transaction (Atomicity)
            
            try (PreparedStatement orderStmt = conn.prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setInt(1, user.id);
                orderStmt.setDouble(2, total);
                orderStmt.executeUpdate();
                
                ResultSet rs = orderStmt.getGeneratedKeys();
                if (rs.next()) {
                    int orderId = rs.getInt(1);
                    try (PreparedStatement itemStmt = conn.prepareStatement(itemQuery)) {
                        for (CartItem item : cart) {
                            itemStmt.setInt(1, orderId);
                            itemStmt.setInt(2, item.product.id);
                            itemStmt.setInt(3, item.quantity);
                            itemStmt.setDouble(4, item.product.price);
                            itemStmt.addBatch();
                        }
                        itemStmt.executeBatch();
                    }
                }
                conn.commit(); // Save both successfully
                return true;
            } catch (SQLException e) {
                conn.rollback(); // Undo if failure occurs
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}