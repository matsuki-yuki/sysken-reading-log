package app.util;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 学籍番号のバリデーションと専攻名変換のテスト。
 */
class StudentIdTest {

    @Test
    void 正しい形式の学籍番号は妥当と判定される() {
        assertTrue(StudentId.isValid("X25089"));
        assertTrue(StudentId.isValid("K00001"));
        assertTrue(StudentId.isValid("M99999"));
    }

    @Test
    void 小文字は大文字に正規化して妥当と判定される() {
        assertTrue(StudentId.isValid("x25089"));
        assertEquals("X25089", StudentId.normalize("x25089"));
    }

    @Test
    void 前後の空白は除去される() {
        assertEquals("X25089", StudentId.normalize("  X25089 "));
        assertTrue(StudentId.isValid("  x25089 "));
    }

    @Test
    void 未定義の専攻記号は不正と判定される() {
        assertFalse(StudentId.isValid("Q25089"));  // Qは専攻記号に無い
        assertFalse(StudentId.isValid("A12345"));
    }

    @Test
    void 桁数が違うと不正と判定される() {
        assertFalse(StudentId.isValid("X2508"));    // 4桁
        assertFalse(StudentId.isValid("X250890"));  // 6桁
        assertFalse(StudentId.isValid("X25O89"));   // O(オー)混入
    }

    @Test
    void nullや空文字は不正と判定される() {
        assertFalse(StudentId.isValid(null));
        assertFalse(StudentId.isValid(""));
        assertEquals("", StudentId.normalize(null));
    }

    @Test
    void 専攻記号から専攻名を導出できる() {
        assertEquals(Optional.of("メディア情報専攻"), StudentId.majorOf("X25089"));
        assertEquals(Optional.of("コンピュータシステム専攻"), StudentId.majorOf("K00001"));
        assertEquals(Optional.of("機械工学専攻"), StudentId.majorOf("M12345"));
    }

    @Test
    void 不正な学籍番号の専攻名は空になる() {
        assertTrue(StudentId.majorOf("Q25089").isEmpty());
        assertTrue(StudentId.majorOf("").isEmpty());
    }
}
