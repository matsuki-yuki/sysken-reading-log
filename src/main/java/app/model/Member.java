package app.model;

/**
 * サークルメンバー1件を表すデータクラス。
 */
public class Member {
    private final String studentId;    // 学籍番号（専攻記号1文字＋数字5桁）
    private final String name;
    private final String registeredAt;

    public Member(String studentId, String name, String registeredAt) {
        this.studentId = studentId;
        this.name = name;
        this.registeredAt = registeredAt;
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getRegisteredAt() { return registeredAt; }
}
