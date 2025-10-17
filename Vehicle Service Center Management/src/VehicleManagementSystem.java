import java.sql.*;
import java.util.*;

public class VehicleManagementSystem {
    static final String DB_URL = "jdbc:mysql://localhost:3306/";
    static final String DB_NAME = "vehicle_service";
    static final String USER = "root";  // change if needed
    static final String PASSWORD = "Tanmayy@03";  // change to your MySQL password

    static Connection con;

    public static void main(String[] args) {
        try {
            // Connect to MySQL server (without DB)
            Connection tempCon = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            Statement st = tempCon.createStatement();
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            System.out.println("✅ Database checked/created successfully!");

            // Connect to database
            con = DriverManager.getConnection(DB_URL + DB_NAME, USER, PASSWORD);
            createTableIfNotExist();

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.println("\n=== VEHICLE MANAGEMENT SYSTEM ===");
                System.out.println("1. Add Vehicle");
                System.out.println("2. View All Vehicles");
                System.out.println("3. Update Vehicle Details");
                System.out.println("4. Delete Vehicle");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                int ch = sc.nextInt();

                switch (ch) {
                    case 1 -> addVehicle(sc);
                    case 2 -> viewVehicles();
                    case 3 -> updateVehicle(sc);
                    case 4 -> deleteVehicle(sc);
                    case 5 -> {
                        System.out.println("👋 Exiting program...");
                        con.close();
                        System.exit(0);
                    }
                    default -> System.out.println("Invalid choice! Please try again.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔧 Create vehicles table automatically
    static void createTableIfNotExist() throws SQLException {
        Statement st = con.createStatement();
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS vehicles (
                vehicle_id INT PRIMARY KEY AUTO_INCREMENT,
                reg_no VARCHAR(20) UNIQUE,
                model VARCHAR(50),
                type VARCHAR(20),
                color VARCHAR(20)
            )
        """;
        st.executeUpdate(createTableSQL);
        System.out.println("✅ Vehicles table checked/created successfully!");
    }

    // ➕ Add Vehicle
    static void addVehicle(Scanner sc) throws SQLException {
        sc.nextLine(); // clear buffer
        System.out.print("Enter Registration No: ");
        String regNo = sc.nextLine();
        System.out.print("Enter Model: ");
        String model = sc.nextLine();
        System.out.print("Enter Type (Car/Bike/Truck): ");
        String type = sc.nextLine();
        System.out.print("Enter Color: ");
        String color = sc.nextLine();

        String sql = "INSERT INTO vehicles (reg_no, model, type, color) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, regNo);
        ps.setString(2, model);
        ps.setString(3, type);
        ps.setString(4, color);

        try {
            ps.executeUpdate();
            System.out.println("✅ Vehicle added successfully!");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("⚠️ Vehicle with this Registration No already exists!");
        }
    }

    // 📋 View All Vehicles
    static void viewVehicles() throws SQLException {
        String sql = "SELECT * FROM vehicles ORDER BY vehicle_id";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        System.out.printf("%-5s %-15s %-20s %-15s %-10s%n", "ID", "RegNo", "Model", "Type", "Color");
        System.out.println("--------------------------------------------------------------");

        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("%-5d %-15s %-20s %-15s %-10s%n",
                    rs.getInt("vehicle_id"),
                    rs.getString("reg_no"),
                    rs.getString("model"),
                    rs.getString("type"),
                    rs.getString("color"));
        }
        if (!found) {
            System.out.println("No vehicles found in database.");
        }
    }

    // ✏️ Update Vehicle
    static void updateVehicle(Scanner sc) throws SQLException {
        System.out.print("Enter Vehicle ID to Update: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter New Model: ");
        String model = sc.nextLine();
        System.out.print("Enter New Type: ");
        String type = sc.nextLine();
        System.out.print("Enter New Color: ");
        String color = sc.nextLine();

        String sql = "UPDATE vehicles SET model = ?, type = ?, color = ? WHERE vehicle_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, model);
        ps.setString(2, type);
        ps.setString(3, color);
        ps.setInt(4, id);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("✅ Vehicle details updated successfully!");
        else
            System.out.println("⚠️ No vehicle found with ID " + id);
    }

    // ❌ Delete Vehicle
    static void deleteVehicle(Scanner sc) throws SQLException {
        System.out.print("Enter Vehicle ID to Delete: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM vehicles WHERE vehicle_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("🗑️ Vehicle deleted successfully!");
        else
            System.out.println("⚠️ No vehicle found with ID " + id);
    }
}
