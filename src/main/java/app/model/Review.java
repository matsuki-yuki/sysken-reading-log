package app.model;

/**
 * 口コミ1件を表すデータクラス。
 * 投稿者は学籍番号(reviewerId)で保持する。
 */
public class Review {
    private final int id;
    private final String isbn;
    private final String reviewerId;   // 投稿者の学籍番号
    private final int rating;          // 星評価 1〜5
    private final String comment;
    private final String postedAt;

    public Review(int id, String isbn, String reviewerId,
                  int rating, String comment, String postedAt) {
        this.id = id;
        this.isbn = isbn;
        this.reviewerId = reviewerId;
        this.rating = rating;
        this.comment = comment;
        this.postedAt = postedAt;
    }

    public int getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getReviewerId() { return reviewerId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public String getPostedAt() { return postedAt; }
}
