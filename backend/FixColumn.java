import java.sql.*;

public class FixColumn {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:6432/realestate";
        String user = "postgres";
        String password = "ZGCATT";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();
            stmt.execute("ALTER TABLE project.proj_apply ADD COLUMN IF NOT EXISTS create_time timestamp DEFAULT CURRENT_TIMESTAMP");
            System.out.println("Column added successfully");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}