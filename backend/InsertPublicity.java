import java.sql.*;

public class InsertPublicity {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:6432/realestate";
        String user = "postgres";
        String password = "ZGCATT";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();

            stmt.execute("DELETE FROM project.proj_publicity");

            String sql = "INSERT INTO project.proj_publicity (apply_id, publicity_content, publicity_start, publicity_end, publicity_status, create_time) " +
                         "VALUES (4, 'Publicity for test project 2', '2026-04-01', '2026-04-15', 'ONGOING', CURRENT_TIMESTAMP)";
            stmt.execute(sql);

            sql = "INSERT INTO project.proj_publicity (apply_id, publicity_content, publicity_start, publicity_end, publicity_status, create_time) " +
                         "VALUES (5, 'Publicity for test project 3', '2026-04-05', '2026-04-20', 'ONGOING', CURRENT_TIMESTAMP)";
            stmt.execute(sql);

            ResultSet rs = stmt.executeQuery("SELECT p.id, p.apply_id, a.proj_name FROM project.proj_publicity p JOIN project.proj_apply a ON p.apply_id = a.id");
            System.out.println("proj_publicity with proj_apply:");
            while (rs.next()) {
                System.out.println("  id=" + rs.getLong("id") + ", apply_id=" + rs.getLong("apply_id") + ", proj_name=" + rs.getString("proj_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}