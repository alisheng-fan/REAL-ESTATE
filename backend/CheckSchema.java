import java.sql.*;

public class CheckSchema {
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:6432/realestate", "postgres", "ZGCATT")) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT column_name FROM information_schema.columns WHERE table_schema='system' AND table_name='sys_dept' ORDER BY ordinal_position");
            System.out.println("Columns in system.sys_dept:");
            while (rs.next()) {
                System.out.println("  " + rs.getString("column_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
