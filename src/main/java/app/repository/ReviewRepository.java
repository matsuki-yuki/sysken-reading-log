package app.repository;

import app.model.Review;
import app.util.StudentId;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

/**
 * 口コミ(reviews)のDB操作を担当するリポジトリ。
 * 1人が同じ本に投稿できる口コミは1件のみ（再投稿は上書き）。
 */
public class ReviewRepository {

    private final Connection conn;

    public ReviewRepository(Connection conn) {
        this.conn = conn;
    }

    /**
     * 口コミを投稿する。同じ投稿者が同じ本に投稿済みの場合は上書き更新する。
     * @throws IllegalArgumentException 星評価が1〜5の範囲外の場合
     */
    public void post(Review review) throws SQLException {
        int rating = review.getRating();
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("星評価は1〜5で指定してください: " + rating);
        }
        String reviewerId = StudentId.normalize(review.getReviewerId());
        // UNIQUE(isbn, reviewer_id) に対して ON CONFLICT で上書き
        String sql = "INSERT INTO reviews (isbn, reviewer_id, rating, comment, posted_at) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON CONFLICT(isbn, reviewer_id) DO UPDATE SET "
                + "rating = excluded.rating, "
                + "comment = excluded.comment, "
                + "posted_at = excluded.posted_at";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, review.getIsbn());
            ps.setString(2, reviewerId);
            ps.setInt(3, rating);
            ps.setString(4, review.getComment());
            ps.setString(5, review.getPostedAt());
            ps.executeUpdate();
        }
    }

    /** 指定した投稿者が、その本に既に投稿済みかを返す。 */
    public boolean hasPosted(String isbn, String reviewerId) throws SQLException {
        String sql = "SELECT 1 FROM reviews WHERE isbn = ? AND reviewer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            ps.setString(2, StudentId.normalize(reviewerId));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** 指定した本の口コミを投稿日時の新しい順で取得する。 */
    public List<Review> findByIsbn(String isbn) throws SQLException {
        String sql = "SELECT * FROM reviews WHERE isbn = ? ORDER BY posted_at DESC";
        List<Review> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Review(
                            rs.getInt("id"),
                            rs.getString("isbn"),
                            rs.getString("reviewer_id"),
                            rs.getInt("rating"),
                            rs.getString("comment"),
                            rs.getString("posted_at")));
                }
            }
        }
        return list;
    }

    /** 指定した本の平均星評価を返す。口コミが0件のときは空を返す。 */
    public OptionalDouble averageRating(String isbn) throws SQLException {
        String sql = "SELECT AVG(rating) AS avg_r, COUNT(*) AS cnt "
                + "FROM reviews WHERE isbn = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt("cnt") > 0) {
                    return OptionalDouble.of(rs.getDouble("avg_r"));
                }
                return OptionalDouble.empty();
            }
        }
    }
}
