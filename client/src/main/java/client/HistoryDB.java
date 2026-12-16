package client;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HistoryDB {
    private final String url;

    public record HistoryRecord(int id, String timestamp, String algorithm, String sequence, int pageFaults) {
        @Override
        public String toString() {
            return String.format("[%s] %s | Последовательность: %s | Ошибок: %d", timestamp, algorithm, sequence, pageFaults);
        }
    }

    public HistoryDB(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
        initTable();
    }

    private void initTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp TEXT NOT NULL,
                algorithm TEXT NOT NULL,
                sequence TEXT NOT NULL,
                page_faults INTEGER NOT NULL
            )
            """;
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка инициализации БД: " + e.getMessage(), e);
        }
    }

    public void save(String algorithm, String sequence, int pageFaults) {
        String sql = "INSERT INTO history(timestamp, algorithm, sequence, page_faults) VALUES (?, ?, ?, ?)";
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, now);
            pstmt.setString(2, algorithm);
            pstmt.setString(3, sequence);
            pstmt.setInt(4, pageFaults);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<HistoryRecord> findAll() {
        List<HistoryRecord> list = new ArrayList<>();
        String sql = "SELECT id, timestamp, algorithm, sequence, page_faults FROM history ORDER BY id DESC";
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new HistoryRecord(
                    rs.getInt("id"),
                    rs.getString("timestamp"),
                    rs.getString("algorithm"),
                    rs.getString("sequence"),
                    rs.getInt("page_faults")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void clear() {
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM history");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
