package app.repository;

import app.model.Member;
import app.util.StudentId;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * メンバー(members)のDB操作を担当するリポジトリ。
 */
public class MemberRepository {

    private final Connection conn;

    public MemberRepository(Connection conn) {
        this.conn = conn;
    }

    /**
     * メンバーを登録する。
     * @throws IllegalArgumentException 学籍番号の形式が不正な場合
     */
    public void add(Member member) throws SQLException {
        String id = StudentId.normalize(member.getStudentId());
        if (!StudentId.isValid(id)) {
            throw new IllegalArgumentException("学籍番号の形式が不正です: " + member.getStudentId());
        }
        String sql = "INSERT INTO members (student_id, name, registered_at) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, member.getName());
            ps.setString(3, member.getRegisteredAt());
            ps.executeUpdate();
        }
    }

    /** 学籍番号でメンバーを検索する。 */
    public Optional<Member> findById(String studentId) throws SQLException {
        String id = StudentId.normalize(studentId);
        String sql = "SELECT * FROM members WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Member(
                            rs.getString("student_id"),
                            rs.getString("name"),
                            rs.getString("registered_at")));
                }
                return Optional.empty();
            }
        }
    }

    /** 全メンバーを取得する。 */
    public List<Member> findAll() throws SQLException {
        String sql = "SELECT * FROM members ORDER BY student_id";
        List<Member> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Member(
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getString("registered_at")));
            }
        }
        return list;
    }
}
