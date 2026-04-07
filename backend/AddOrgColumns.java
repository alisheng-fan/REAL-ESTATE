import java.sql.*;

public class AddOrgColumns {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:6432/realestate";
        String user = "postgres";
        String password = "ZGCATT";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();
            
            // Add new columns if they don't exist
            String[] columns = {
                "ALTER TABLE system.sys_dept ADD COLUMN IF NOT EXISTS district VARCHAR(100)",
                "ALTER TABLE system.sys_dept ADD COLUMN IF NOT EXISTS address VARCHAR(255)",
                "ALTER TABLE system.sys_dept ADD COLUMN IF NOT EXISTS department_code VARCHAR(50)",
                "ALTER TABLE system.sys_dept ADD COLUMN IF NOT EXISTS org_type VARCHAR(50)",
                "ALTER TABLE system.sys_dept ADD COLUMN IF NOT EXISTS remarks TEXT"
            };
            
            for (String sql : columns) {
                try {
                    stmt.execute(sql);
                    System.out.println("Executed: " + sql);
                } catch (SQLException e) {
                    System.out.println("Note: " + e.getMessage());
                }
            }
            
            // Verify columns
            ResultSet rs = stmt.executeQuery("SELECT column_name FROM information_schema.columns WHERE table_schema='system' AND table_name='sys_dept'");
            System.out.println("\nCurrent columns in system.sys_dept:");
            while (rs.next()) {
                System.out.println("  " + rs.getString("column_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
