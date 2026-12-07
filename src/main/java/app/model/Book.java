package app.model;

/**
 * 蔵書1件を表すデータクラス。
 */
public class Book {
    private final String isbn;
    private final String title;
    private final String author;
    private boolean lent;
    private String lentTo;          // 借りている人の学籍番号（未貸出時はnull）
    private final String registeredAt;

    public Book(String isbn, String title, String author,
                boolean lent, String lentTo, String registeredAt) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.lent = lent;
        this.lentTo = lentTo;
        this.registeredAt = registeredAt;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isLent() { return lent; }
    public void setLent(boolean lent) { this.lent = lent; }
    public String getLentTo() { return lentTo; }
    public void setLentTo(String lentTo) { this.lentTo = lentTo; }
    public String getRegisteredAt() { return registeredAt; }
}
