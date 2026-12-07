package app.util;

import org.junit.jupiter.api.Test;

import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ISBN検証と星マーク表示のテスト。
 */
class FormatTest {

    @Test
    void 正しいISBNは妥当と判定される() {
        assertTrue(Format.isValidIsbn("9781234567897"));
        assertTrue(Format.isValidIsbn(" 9781234567897 "));  // 空白は除去
    }

    @Test
    void 桁数不足や数字以外のISBNは不正と判定される() {
        assertFalse(Format.isValidIsbn("978123456789"));    // 12桁
        assertFalse(Format.isValidIsbn("97812345678970"));  // 14桁
        assertFalse(Format.isValidIsbn("978-1234567897"));  // ハイフン混入
        assertFalse(Format.isValidIsbn(null));
    }

    @Test
    void 平均評価を星マークに変換できる() {
        assertEquals("★★★★☆", Format.stars(OptionalDouble.of(4.3)));  // 四捨五入で4
        assertEquals("★★★★★", Format.stars(OptionalDouble.of(4.6)));  // 四捨五入で5
        assertEquals("★★★☆☆", Format.stars(OptionalDouble.of(3.0)));
        assertEquals("★☆☆☆☆", Format.stars(OptionalDouble.of(1.0)));
    }

    @Test
    void 口コミが無い場合は評価なしと表示する() {
        assertEquals("評価なし", Format.stars(OptionalDouble.empty()));
    }
}
