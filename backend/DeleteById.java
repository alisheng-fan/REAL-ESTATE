import java.sql.*;

public class DeleteById {
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:6432/realestate", "postgres", "ZGCATT")) {
            Statement stmt = conn.createStatement();
            
            // Delete all existing orgs
            stmt.executeUpdate("DELETE FROM system.sys_dept");
            System.out.println("Deleted all orgs");
            
            // Insert fresh test data with explicit IDs
            String sql = "INSERT INTO system.sys_dept (id, parent_id, name, org_type, status, sort, district, address, department_code, remarks) " +
                         "VALUES (1, 0, '总公司', '本组织', 1, 0, '北京', '北京朝阳区', '001', '顶级组织')";
            stmt.executeUpdate(sql);
            
            sql = "INSERT INTO system.sys_dept (id, parent_id, name, org_type, status, sort, district, address, department_code, remarks) " +
                         "VALUES (2, 1, '分公司A', '本组织', 1, 1, '上海', '上海浦东', '002', 'A分公司')";
            stmt.executeUpdate(sql);
            
            sql = "INSERT INTO system.sys_dept (id, parent_id, name, org_type, status, sort, district, address, department_code, remarks) " +
                         "VALUES (3, 1, '分公司B', '房地产业务第三方公司', 1, 2, '深圳', '深圳南山', '003', 'B分公司')";
            stmt.executeUpdate(sql);
            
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
