package app.repository;

import app.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 蔵書(books)のDB操作を担当するリポジトリ。
 */
public class BookRepository {

    private final Connection conn;

    public BookRepository(Connection conn) {
        this.conn = conn;
    }

    /** 蔵書を1件登録する。 */
    public void add(Book book) throws SQLException {
        String sql = "INSERT INTO books "
                + "(isbn, title, author, is_lent, lent_to, registered_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setInt(4, book.isLent() ? 1 : 0);
            ps.setString(5, book.getLentTo());
            ps.setString(6, book.getRegisteredAt());
            ps.executeUpdate();
        }
    }

    /** ISBNで蔵書を検索する。見つからなければ空のOptionalを返す。 */
    public Optional<Book> findByIsbn(String isbn) throws SQLException {
        String sql = "SELECT * FROM books WHERE isbn = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    /** 全蔵書を登録日時順で取得する。 */
    public List<Book> findAll() throws SQLException {
        String sql = "SELECT * FROM books ORDER BY registered_at";
        List<Book> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** 貸出状態を更新する。 */
    public void updateLentStatus(String isbn, boolean lent, String lentTo)
            throws SQLException {
        String sql = "UPDATE books SET is_lent = ?, lent_to = ? WHERE isbn = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lent ? 1 : 0);
            ps.setString(2, lentTo);
            ps.setString(3, isbn);
            ps.executeUpdate();
        }
    }

    /** 蔵書を削除する。紐づく口コミ・履歴もCASCADEで削除される。 */
    public void delete(String isbn) throws SQLException {
        String sql = "DELETE FROM books WHERE isbn = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            ps.executeUpdate();
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
                rs.getString("isbn"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getInt("is_lent") == 1,
                rs.getString("lent_to"),
                rs.getString("registered_at"));
    }
}
