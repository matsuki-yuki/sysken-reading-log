package app.repository;

import app.model.LendingRecord;
import app.util.StudentId;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 貸出履歴(lending_history)のDB操作を担当するリポジトリ。
 */
public class LendingHistoryRepository {

    private final Connection conn;

    public LendingHistoryRepository(Connection conn) {
        this.conn = conn;
    }

    /** 貸出記録を1件追加する（返却日時は空）。 */
    public void recordLending(String isbn, String borrowerId,
                              String lentAt, String dueDate) throws SQLException {
        String sql = "INSERT INTO lending_history "
                + "(isbn, borrower_id, lent_at, due_date, returned_at) "
                + "VALUES (?, ?, ?, ?, NULL)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            ps.setString(2, StudentId.normalize(borrowerId));
            ps.setString(3, lentAt);
            ps.setString(4, dueDate);
            ps.executeUpdate();
        }
    }

    /**
     * 指定した本の未返却レコードに返却日時を記録する。
     * @return 更新された行数（通常1、対象が無ければ0）
     */
    public int recordReturn(String isbn, String returnedAt) throws SQLException {
        String sql = "UPDATE lending_history SET returned_at = ? "
                + "WHERE isbn = ? AND returned_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, returnedAt);
            ps.setString(2, isbn);
            return ps.executeUpdate();
        }
    }

    /**
     * 指定した借り手が、期限を過ぎた未返却の本を持っているかを返す。
     * 「未返却(returned_at IS NULL) かつ 返却期限 < 本日」を期限超過とみなす。
     *
     * @param borrowerId 借り手の学籍番号
     * @param today      本日の日付（ISO8601、例: "2026-07-25"）
     */
    public boolean hasOverdue(String borrowerId, String today) throws SQLException {
        String sql = "SELECT 1 FROM lending_history "
                + "WHERE borrower_id = ? AND returned_at IS NULL AND due_date < ? "
                + "LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, StudentId.normalize(borrowerId));
            ps.setString(2, today);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** 指定した本の貸出履歴を、貸出日時の新しい順で取得する。 */
    public List<LendingRecord> findByIsbn(String isbn) throws SQLException {
        String sql = "SELECT * FROM lending_history WHERE isbn = ? ORDER BY lent_at DESC";
        List<LendingRecord> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new LendingRecord(
                            rs.getInt("id"),
                            rs.getString("isbn"),
                            rs.getString("borrower_id"),
                            rs.getString("lent_at"),
                            rs.getString("due_date"),
                            rs.getString("returned_at")));
                }
            }
        }
        return list;
    }
}
