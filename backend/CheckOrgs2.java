import java.sql.*;

public class CheckOrgs2 {
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:6432/realestate", "postgres", "ZGCATT")) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, parent_id, name, org_type FROM system.sys_dept WHERE deleted=0 ORDER BY id");
            System.out.println("=== Non-deleted orgs ===");
            while (rs.next()) {
                System.out.println("id=" + rs.getLong("id") + ", parent_id=" + rs.getLong("parent_id") + ", name=" + rs.getString("name") + ", org_type=" + rs.getString("org_type"));
            }
            // Count total
            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM system.sys_dept WHERE deleted=0");
            if (rs2.next()) {
                System.out.println("Total: " + rs2.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
