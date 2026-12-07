package app.model;

/**
 * 貸出履歴1件を表すデータクラス。
 */
public class LendingRecord {
    private final int id;
    private final String isbn;
    private final String borrowerId;   // 借りた人の学籍番号
    private final String lentAt;       // 貸出日時（ISO8601）
    private final String dueDate;      // 返却期限（ISO8601の日付）
    private final String returnedAt;   // 返却日時（未返却時はnull）

    public LendingRecord(int id, String isbn, String borrowerId,
                         String lentAt, String dueDate, String returnedAt) {
        this.id = id;
        this.isbn = isbn;
        this.borrowerId = borrowerId;
        this.lentAt = lentAt;
        this.dueDate = dueDate;
        this.returnedAt = returnedAt;
    }

    public int getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getBorrowerId() { return borrowerId; }
    public String getLentAt() { return lentAt; }
    public String getDueDate() { return dueDate; }
    public String getReturnedAt() { return returnedAt; }

    /** 未返却かどうか。 */
    public boolean isOutstanding() {
        return returnedAt == null;
    }
}
