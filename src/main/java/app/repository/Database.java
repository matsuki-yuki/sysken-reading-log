package app.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * SQLiteへの接続を管理し、テーブルを初期化するユーティリティ。
 *
 * 外部キー制約(ON DELETE CASCADE)を効かせるため、
 * 接続ごとに PRAGMA foreign_keys = ON を実行する。
 */
public class Database {

    private final String url;

    /**
     * @param dbPath SQLiteのファイルパス。":memory:" を渡すとインメモリDBになる。
     */
    public Database(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
    }

    /** 新しい接続を取得する。外部キー制約を有効化した状態で返す。 */
    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(url);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    /** 全テーブルを作成する（存在しなければ）。 */
    public void initialize(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS members (
                    student_id    TEXT PRIMARY KEY,
                    name          TEXT NOT NULL,
                    registered_at TEXT NOT NULL
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS books (
                    isbn          TEXT PRIMARY KEY,
                    title         TEXT NOT NULL,
                    author        TEXT,
                    is_lent       INTEGER NOT NULL DEFAULT 0,
                    lent_to       TEXT,
                    registered_at TEXT NOT NULL
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS reviews (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    isbn        TEXT NOT NULL,
                    reviewer_id TEXT NOT NULL,
                    rating      INTEGER NOT NULL,
                    comment     TEXT,
                    posted_at   TEXT NOT NULL,
                    UNIQUE (isbn, reviewer_id),
                    FOREIGN KEY (isbn) REFERENCES books(isbn) ON DELETE CASCADE
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS lending_history (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    isbn        TEXT NOT NULL,
                    borrower_id TEXT NOT NULL,
                    lent_at     TEXT NOT NULL,
                    due_date    TEXT NOT NULL,
                    returned_at TEXT,
                    FOREIGN KEY (isbn) REFERENCES books(isbn) ON DELETE CASCADE
                )
                """);
        }
    }
}
