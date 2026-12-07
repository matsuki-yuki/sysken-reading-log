package app.repository;

import app.model.Member;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class MemberRepositoryTest {

    private Connection conn;
    private MemberRepository repo;

    @BeforeEach
    void setUp() throws Exception {
        Database db = new Database(":memory:");
        conn = db.getConnection();
        db.initialize(conn);
        repo = new MemberRepository(conn);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (conn != null) conn.close();
    }

    @Test
    void メンバーを登録して学籍番号で取得できる() throws Exception {
        repo.add(new Member("X25089", "山田太郎", "2026-07-25T10:00:00"));

        var found = repo.findById("X25089");
        assertTrue(found.isPresent());
        assertEquals("山田太郎", found.get().getName());
    }

    @Test
    void 小文字の学籍番号でも大文字に正規化して登録取得できる() throws Exception {
        repo.add(new Member("x25089", "山田太郎", "2026-07-25T10:00:00"));

        assertTrue(repo.findById("X25089").isPresent());
        assertTrue(repo.findById("x25089").isPresent());
    }

    @Test
    void 不正な形式の学籍番号は登録できない() {
        assertThrows(IllegalArgumentException.class,
                () -> repo.add(new Member("Q25089", "誰か", "2026-07-25T10:00:00")));
    }

    @Test
    void 存在しない学籍番号は空を返す() throws Exception {
        assertTrue(repo.findById("K00000").isEmpty());
    }

    @Test
    void 全メンバーを取得できる() throws Exception {
        repo.add(new Member("X25089", "A", "2026-07-25T10:00:00"));
        repo.add(new Member("K25001", "B", "2026-07-25T10:01:00"));
        assertEquals(2, repo.findAll().size());
    }
}
