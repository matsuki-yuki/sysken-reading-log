package app.repository;

import app.model.Book;
import app.model.LendingRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LendingHistoryRepositoryTest {

    private Connection conn;
    private BookRepository bookRepo;
    private LendingHistoryRepository historyRepo;

    private static final String ISBN = "9781234567897";
    private static final String TODAY = "2026-07-25";

    @BeforeEach
    void setUp() throws Exception {
        Database db = new Database(":memory:");
        conn = db.getConnection();
        db.initialize(conn);
        bookRepo = new BookRepository(conn);
        historyRepo = new LendingHistoryRepository(conn);
        bookRepo.add(new Book(ISBN, "Java入門", "著者A", false, null, "2026-07-01T09:00:00"));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (conn != null) conn.close();
    }

    @Test
    void 貸出記録を追加して取得できる() throws Exception {
        historyRepo.recordLending(ISBN, "X25089", "2026-07-25T10:00:00", "2026-08-08");

        List<LendingRecord> history = historyRepo.findByIsbn(ISBN);
        assertEquals(1, history.size());
        assertEquals("X25089", history.get(0).getBorrowerId());
        assertTrue(history.get(0).isOutstanding());  // まだ未返却
    }

    @Test
    void 返却で未返却レコードに返却日時が入る() throws Exception {
        historyRepo.recordLending(ISBN, "X25089", "2026-07-25T10:00:00", "2026-08-08");

        int updated = historyRepo.recordReturn(ISBN, "2026-07-28T15:00:00");
        assertEquals(1, updated);

        LendingRecord rec = historyRepo.findByIsbn(ISBN).get(0);
        assertFalse(rec.isOutstanding());
        assertEquals("2026-07-28T15:00:00", rec.getReturnedAt());
    }

    @Test
    void 期限内の未返却があるだけでは期限超過にならない() throws Exception {
        // 期限は未来(8/8)、本日は7/25
        historyRepo.recordLending(ISBN, "X25089", "2026-07-25T10:00:00", "2026-08-08");
        assertFalse(historyRepo.hasOverdue("X25089", TODAY));
    }

    @Test
    void 期限を過ぎた未返却があると期限超過と判定される() throws Exception {
        // 期限は過去(7/20)、本日は7/25 → 超過
        historyRepo.recordLending(ISBN, "X25089", "2026-07-10T10:00:00", "2026-07-20");
        assertTrue(historyRepo.hasOverdue("X25089", TODAY));
    }

    @Test
    void 期限超過でも返却済みなら期限超過に数えない() throws Exception {
        historyRepo.recordLending(ISBN, "X25089", "2026-07-10T10:00:00", "2026-07-20");
        historyRepo.recordReturn(ISBN, "2026-07-24T10:00:00");
        assertFalse(historyRepo.hasOverdue("X25089", TODAY));
    }

    @Test
    void 別の人の期限超過は影響しない() throws Exception {
        historyRepo.recordLending(ISBN, "X25089", "2026-07-10T10:00:00", "2026-07-20");
        // K25001 は何も借りていない
        assertFalse(historyRepo.hasOverdue("K25001", TODAY));
    }
}
