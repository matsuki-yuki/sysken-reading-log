package app.repository;

import app.model.Book;
import app.model.Review;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.*;

class ReviewRepositoryTest {

    private Connection conn;
    private BookRepository bookRepo;
    private ReviewRepository reviewRepo;

    private static final String ISBN = "9781234567897";

    private Review review(String reviewerId, int rating, String comment) {
        return new Review(0, ISBN, reviewerId, rating, comment, "2026-07-25T10:00:00");
    }

    @BeforeEach
    void setUp() throws Exception {
        Database db = new Database(":memory:");
        conn = db.getConnection();
        db.initialize(conn);
        bookRepo = new BookRepository(conn);
        reviewRepo = new ReviewRepository(conn);
        bookRepo.add(new Book(ISBN, "Java入門", "著者A", false, null, "2026-07-25T09:00:00"));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (conn != null) conn.close();
    }

    @Test
    void 複数人が投稿でき件数分だけ保存される() throws Exception {
        reviewRepo.post(review("X25089", 5, "とても良い"));
        reviewRepo.post(review("K25001", 3, "普通"));
        assertEquals(2, reviewRepo.findByIsbn(ISBN).size());
    }

    @Test
    void 同じ人が再投稿すると上書きされ件数は増えない() throws Exception {
        reviewRepo.post(review("X25089", 5, "最初の評価"));
        reviewRepo.post(review("X25089", 2, "考え直した"));

        var reviews = reviewRepo.findByIsbn(ISBN);
        assertEquals(1, reviews.size());               // 件数は1のまま
        assertEquals(2, reviews.get(0).getRating());    // 内容は上書き後
        assertEquals("考え直した", reviews.get(0).getComment());
    }

    @Test
    void 投稿済みかどうかを判定できる() throws Exception {
        assertFalse(reviewRepo.hasPosted(ISBN, "X25089"));
        reviewRepo.post(review("X25089", 4, "良い"));
        assertTrue(reviewRepo.hasPosted(ISBN, "X25089"));
    }

    @Test
    void 星評価が範囲外なら例外を投げる() {
        assertThrows(IllegalArgumentException.class, () -> reviewRepo.post(review("X25089", 0, "低")));
        assertThrows(IllegalArgumentException.class, () -> reviewRepo.post(review("X25089", 6, "高")));
    }

    @Test
    void 平均評価を計算できる() throws Exception {
        reviewRepo.post(review("X25089", 5, "a"));
        reviewRepo.post(review("K25001", 2, "b"));

        OptionalDouble avg = reviewRepo.averageRating(ISBN);
        assertTrue(avg.isPresent());
        assertEquals(3.5, avg.getAsDouble(), 0.0001);
    }

    @Test
    void 口コミが0件なら平均は空を返す() throws Exception {
        assertTrue(reviewRepo.averageRating(ISBN).isEmpty());
    }

    @Test
    void 本を削除すると口コミもCASCADE削除される() throws Exception {
        reviewRepo.post(review("X25089", 4, "消えるはず"));
        bookRepo.delete(ISBN);
        assertTrue(reviewRepo.findByIsbn(ISBN).isEmpty());
    }
}
