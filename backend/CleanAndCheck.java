import java.sql.*;

public class CleanAndCheck {
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:6432/realestate", "postgres", "ZGCATT")) {
            Statement stmt = conn.createStatement();
            
            // Check for duplicates by name
            ResultSet rs = stmt.executeQuery("SELECT name, COUNT(*) as cnt FROM system.sys_dept WHERE deleted=0 GROUP BY name HAVING COUNT(*) > 1");
            System.out.println("Duplicate names:");
            while (rs.next()) {
                System.out.println("  " + rs.getString("name") + ": " + rs.getInt("cnt"));
            }
            
            // Show all data
            rs = stmt.executeQuery("SELECT id, parent_id, name, org_type FROM system.sys_dept WHERE deleted=0 ORDER BY id");
            System.out.println("\nAll orgs:");
            while (rs.next()) {
                System.out.println("  id=" + rs.getLong("id") + ", parent_id=" + rs.getLong("parent_id") + ", name=" + rs.getString("name") + ", org_type=" + rs.getString("org_type"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
