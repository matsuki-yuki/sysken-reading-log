package app.util;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * 学籍番号のバリデーションと、専攻記号から専攻名への変換を担うユーティリティ。
 *
 * 学籍番号の形式: 専攻記号1文字（K/X/E/V/M）＋ 半角数字5桁（例: X25089）
 */
public final class StudentId {

    /** 学籍番号の形式を表す正規表現。 */
    private static final Pattern PATTERN = Pattern.compile("^[KXEVM][0-9]{5}$");

    /** 専攻記号 → 専攻名の対応。表示時に用いる。 */
    private static final Map<Character, String> MAJORS = new LinkedHashMap<>();
    static {
        MAJORS.put('K', "コンピュータシステム専攻");
        MAJORS.put('X', "メディア情報専攻");
        MAJORS.put('E', "電気工学専攻");
        MAJORS.put('V', "電子情報工学専攻");
        MAJORS.put('M', "機械工学専攻");
    }

    private StudentId() {}

    /**
     * 入力文字列を正規化する。前後の空白を除去し、英字を大文字に変換する。
     * nullが渡された場合は空文字を返す。
     */
    public static String normalize(String raw) {
        if (raw == null) return "";
        return raw.trim().toUpperCase();
    }

    /**
     * 正規化後の文字列が学籍番号として妥当かを判定する。
     */
    public static boolean isValid(String raw) {
        return PATTERN.matcher(normalize(raw)).matches();
    }

    /**
     * 学籍番号から専攻名を求める。妥当でない場合は空を返す。
     */
    public static Optional<String> majorOf(String raw) {
        String s = normalize(raw);
        if (!PATTERN.matcher(s).matches()) {
            return Optional.empty();
        }
        return Optional.ofNullable(MAJORS.get(s.charAt(0)));
    }
}
