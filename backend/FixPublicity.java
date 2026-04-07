import java.sql.*;

public class FixPublicity {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:6432/realestate";
        String user = "postgres";
        String password = "ZGCATT";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();

            // Delete publicity records where apply is soft-deleted
            String sql = "DELETE FROM project.proj_publicity WHERE apply_id IN (SELECT id FROM project.proj_apply WHERE deleted=1)";
            int deleted = stmt.executeUpdate(sql);
            System.out.println("Deleted " + deleted + " invalid publicity records");

            // Verify
            ResultSet rs = stmt.executeQuery("SELECT p.id, p.apply_id, a.proj_name FROM project.proj_publicity p JOIN project.proj_apply a ON p.apply_id = a.id WHERE a.deleted=0");
            System.out.println("Valid publicity records:");
            while (rs.next()) {
                System.out.println("  id=" + rs.getLong("id") + ", apply_id=" + rs.getLong("apply_id") + ", proj_name=" + rs.getString("proj_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}