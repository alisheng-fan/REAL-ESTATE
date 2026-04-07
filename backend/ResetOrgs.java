import java.sql.*;

public class ResetOrgs {
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:6432/realestate", "postgres", "ZGCATT")) {
            Statement stmt = conn.createStatement();
            
            // Delete all existing orgs
            stmt.executeUpdate("DELETE FROM system.sys_dept");
            System.out.println("Deleted all orgs");
            
            // Insert fresh test data with English names to avoid encoding issues
            stmt.executeUpdate("INSERT INTO system.sys_dept (id, parent_id, name, org_type, status, sort, district, address, department_code, remarks) VALUES (1, 0, 'HQ', 'ORG_TYPE_1', 1, 0, 'Beijing', 'Beijing Chaoyang', '001', 'HQ org')");
            stmt.executeUpdate("INSERT INTO system.sys_dept (id, parent_id, name, org_type, status, sort, district, address, department_code, remarks) VALUES (2, 1, 'Branch A', 'ORG_TYPE_1', 1, 1, 'Shanghai', 'Shanghai Pudong', '002', 'Branch A')");
            stmt.executeUpdate("INSERT INTO system.sys_dept (id, parent_id, name, org_type, status, sort, district, address, department_code, remarks) VALUES (3, 1, 'Branch B', 'ORG_TYPE_2', 1, 2, 'Shenzhen', 'Shenzhen Nanshan', '003', 'Branch B')");
            stmt.executeUpdate("INSERT INTO system.sys_dept (id, parent_id, name, org_type, status, sort, district, address, department_code, remarks) VALUES (4, 2, 'Branch A Child', 'ORG_TYPE_1', 1, 3, 'Guangzhou', 'Guangzhou Tianhe', '004', 'A child')");
            
            // Verify
            ResultSet rs = stmt.executeQuery("SELECT id, parent_id, name, org_type FROM system.sys_dept ORDER BY id");
            System.out.println("Current orgs:");
            while (rs.next()) {
                System.out.println("  id=" + rs.getLong("id") + ", parent_id=" + rs.getLong("parent_id") + ", name=" + rs.getString("name") + ", org_type=" + rs.getString("org_type"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
