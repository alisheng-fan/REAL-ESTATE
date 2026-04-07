import java.sql.*;

public class CheckData {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:6432/realestate";
        String user = "postgres";
        String password = "ZGCATT";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM project.proj_publicity LIMIT 5");
            System.out.println("proj_publicity data:");
            while (rs.next()) {
                System.out.println("  id=" + rs.getLong("id") + ", apply_id=" + rs.getLong("apply_id"));
            }
            rs.close();

            rs = stmt.executeQuery("SELECT COUNT(*) FROM project.proj_apply");
            rs.next();
            System.out.println("proj_apply count: " + rs.getInt(1));
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}