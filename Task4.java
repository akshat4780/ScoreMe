T4	Fix: Connection Leak in ReportDAO
Marks: 20  |  Fix without changing query logic or mapRow()
  MAINTENANCE    

After running for approximately 6 hours under moderate load, the application hangs. The DBA has confirmed connection pool exhaustion. Find and fix the resource leak.

public class ReportDAO {
 
    private DataSource dataSource;
 
    public List<ReportEntry> fetchMonthlyReport(String accountId,
                                                  int month, int year)
                                                  throws SQLException {
        Connection conn = dataSource.getConnection();
        PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM report_entries " +
            "WHERE account_id = ? AND MONTH(entry_date) = ? " +
            "AND YEAR(entry_date) = ?"
        );
        ps.setString(1, accountId);
        ps.setInt(2, month);
        ps.setInt(3, year);
 
        ResultSet rs = ps.executeQuery();
        List<ReportEntry> entries = new ArrayList<>();
 
        while (rs.next()) {
            entries.add(mapRow(rs));
        }
        return entries;    // conn, ps, rs are never closed
    }
}

Use try-with-resources. Ensure correct closure order: ResultSet → PreparedStatement → Connection.


Ans:



public class ReportDAO {

    private DataSource dataSource;

    public class ReportDAO {

    private DataSource dataSource;

    public List<ReportEntry> fetchMonthlyReport(String accountId,
                                                 int month,
                                                 int year) {

        List<ReportEntry> entries = new ArrayList<>();

        String sql =
            "SELECT * FROM report_entries " +
            "WHERE account_id = ? AND MONTH(entry_date) = ? " +
            "AND YEAR(entry_date) = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountId);
            ps.setInt(2, month);
            ps.setInt(3, year);
             // FIX: ResultSet declared inside try-with-resources to ensure proper closure
            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    entries.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {

            // FIX: handle exception properly (no silent failure)
            System.err.println("Error fetching monthly report: " + e.getMessage());
        }

        return entries;
    }
}