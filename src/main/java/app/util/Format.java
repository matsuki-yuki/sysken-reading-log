package app.util;

import java.util.OptionalDouble;
import java.util.regex.Pattern;

/**
 * ISBNの検証と、平均評価の星マーク表示を担うユーティリティ。
 */
public final class Format {

    /** ISBN(13桁の半角数字)を表す正規表現。 */
    private static final Pattern ISBN13 = Pattern.compile("^[0-9]{13}$");

    private Format() {}

    /**
     * ISBNとして妥当かを判定する。前後の空白は除去して判定する。
     */
    public static boolean isValidIsbn(String raw) {
        if (raw == null) return false;
        return ISBN13.matcher(raw.trim()).matches();
    }

    /**
     * 平均評価を星マーク5文字で表す（四捨五入して整数に丸める）。
     * 例: 4.3 → "★★★★☆"
     * 口コミが無い場合（空）は "評価なし" を返す。
     */
    public static String stars(OptionalDouble average) {
        if (average.isEmpty()) {
            return "評価なし";
        }
        int filled = (int) Math.round(average.getAsDouble());
        if (filled < 0) filled = 0;
        if (filled > 5) filled = 5;
        return "★".repeat(filled) + "☆".repeat(5 - filled);
    }
}
