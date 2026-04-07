import java.sql.*;

public class CheckOrgs {
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:6432/realestate", "postgres", "ZGCATT")) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, parent_id, name, org_type FROM system.sys_dept ORDER BY id");
            System.out.println("=== All orgs in database ===");
            while (rs.next()) {
                System.out.println("id=" + rs.getLong("id") + ", parent_id=" + rs.getLong("parent_id") + ", name=" + rs.getString("name") + ", org_type=" + rs.getString("org_type"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
