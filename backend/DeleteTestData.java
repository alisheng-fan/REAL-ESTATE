import java.sql.*;

public class DeleteTestData {
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:6432/realestate", "postgres", "ZGCATT")) {
            Statement stmt = conn.createStatement();
            
            // Soft delete test data
            int deleted = stmt.executeUpdate("DELETE FROM system.sys_dept WHERE name LIKE '%测试%'");
            System.out.println("Deleted " + deleted + " test records");
            
            // Verify remaining
            ResultSet rs = stmt.executeQuery("SELECT id, name FROM system.sys_dept WHERE deleted=0");
            System.out.println("Remaining orgs:");
            while (rs.next()) {
                System.out.println("  id=" + rs.getLong("id") + ", name=" + rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
