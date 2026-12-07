package app.repository;

import app.model.Book;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class BookRepositoryTest {

    private Connection conn;
    private BookRepository repo;

    private Book sample(String isbn, String title) {
        return new Book(isbn, title, "著者A", false, null, "2026-07-25T10:00:00");
    }

    @BeforeEach
    void setUp() throws Exception {
        Database db = new Database(":memory:");
        conn = db.getConnection();
        db.initialize(conn);
        repo = new BookRepository(conn);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (conn != null) conn.close();
    }

    @Test
    void 登録した本をISBNで取得できる() throws Exception {
        repo.add(sample("9781234567897", "Java入門"));
        var found = repo.findByIsbn("9781234567897");
        assertTrue(found.isPresent());
        assertEquals("Java入門", found.get().getTitle());
        assertFalse(found.get().isLent());
    }

    @Test
    void 存在しないISBNは空を返す() throws Exception {
        assertTrue(repo.findByIsbn("0000000000000").isEmpty());
    }

    @Test
    void 貸出状態と借り手を更新できる() throws Exception {
        repo.add(sample("9781234567897", "Java入門"));
        repo.updateLentStatus("9781234567897", true, "X25089");

        Book b = repo.findByIsbn("9781234567897").orElseThrow();
        assertTrue(b.isLent());
        assertEquals("X25089", b.getLentTo());
    }

    @Test
    void 本を削除できる() throws Exception {
        repo.add(sample("9781234567897", "Java入門"));
        repo.delete("9781234567897");
        assertTrue(repo.findByIsbn("9781234567897").isEmpty());
    }

    @Test
    void 全件取得できる() throws Exception {
        repo.add(sample("9781111111116", "本1"));
        repo.add(sample("9782222222225", "本2"));
        assertEquals(2, repo.findAll().size());
    }
}
