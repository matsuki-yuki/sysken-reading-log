package app.service;

import app.model.Book;
import app.repository.BookRepository;
import app.repository.LendingHistoryRepository;
import app.repository.MemberRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 貸出・返却の一連の処理をまとめるサービス層。
 * booksテーブルの状態更新と lending_history への記録を、
 * 画面から見て1つの操作として扱えるようにする。
 */
public class LendingService {

    /** 処理結果を表す。成功可否とメッセージを持つ。 */
    public record Result(boolean ok, String message) {
        public static Result ok(String m) { return new Result(true, m); }
        public static Result fail(String m) { return new Result(false, m); }
    }

    private final BookRepository books;
    private final MemberRepository members;
    private final LendingHistoryRepository history;

    public LendingService(BookRepository books,
                          MemberRepository members,
                          LendingHistoryRepository history) {
        this.books = books;
        this.members = members;
        this.history = history;
    }

    /**
     * 貸出処理。
     * 借り手の存在確認・期限超過チェック・本の在庫確認を行い、
     * 問題なければ貸出状態を更新して履歴に記録する。
     *
     * @param isbn       貸し出す本のISBN
     * @param borrowerId 借り手の学籍番号（正規化済みを想定）
     * @param dueDate    返却期限
     * @param today      本日の日付（期限超過判定の基準）
     */
    public Result lend(String isbn, String borrowerId,
                       LocalDate dueDate, LocalDate today) throws SQLException {
        // 借り手が登録済みか
        if (members.findById(borrowerId).isEmpty()) {
            return Result.fail("未登録の学籍番号です: " + borrowerId);
        }
        // 期限超過の未返却本を持っていないか
        if (history.hasOverdue(borrowerId, today.toString())) {
            return Result.fail("返却期限を過ぎた未返却の本があるため、貸出できません");
        }
        // 本が存在するか
        Optional<Book> book = books.findByIsbn(isbn);
        if (book.isEmpty()) {
            return Result.fail("未登録の本です: " + isbn);
        }
        // 在庫があるか
        if (book.get().isLent()) {
            return Result.fail("この本はすでに貸出中です");
        }
        // 期限が過去でないか
        if (dueDate.isBefore(today)) {
            return Result.fail("返却期限に過去の日付は指定できません");
        }

        String now = LocalDateTime.now().toString();
        books.updateLentStatus(isbn, true, borrowerId);
        history.recordLending(isbn, borrowerId, now, dueDate.toString());
        return Result.ok("貸出しました（返却期限: " + dueDate + "）");
    }

    /**
     * 返却処理。本の貸出状態を解除し、履歴の未返却レコードに返却日時を記録する。
     */
    public Result giveBack(String isbn) throws SQLException {
        Optional<Book> book = books.findByIsbn(isbn);
        if (book.isEmpty()) {
            return Result.fail("未登録の本です: " + isbn);
        }
        if (!book.get().isLent()) {
            return Result.fail("この本は貸出中ではありません");
        }
        String now = LocalDateTime.now().toString();
        books.updateLentStatus(isbn, false, null);
        history.recordReturn(isbn, now);
        return Result.ok("返却しました");
    }
}
