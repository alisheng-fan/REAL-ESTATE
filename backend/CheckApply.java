import java.sql.*;

public class CheckApply {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:6432/realestate";
        String user = "postgres";
        String password = "ZGCATT";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();

            System.out.println("=== proj_apply (non-deleted) ===");
            ResultSet rs = stmt.executeQuery("SELECT id, proj_name FROM project.proj_apply WHERE deleted=0");
            while (rs.next()) {
                System.out.println("  id=" + rs.getLong("id") + ", proj_name=" + rs.getString("proj_name"));
            }
            rs.close();

            System.out.println("=== proj_publicity ===");
            rs = stmt.executeQuery("SELECT id, apply_id FROM project.proj_publicity");
            while (rs.next()) {
                System.out.println("  id=" + rs.getLong("id") + ", apply_id=" + rs.getLong("apply_id"));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}