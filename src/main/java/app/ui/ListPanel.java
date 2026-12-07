package app.ui;

import app.Main;
import app.model.Book;
import app.model.LendingRecord;
import app.model.Review;
import app.repository.BookRepository;
import app.repository.LendingHistoryRepository;
import app.repository.MemberRepository;
import app.repository.ReviewRepository;
import app.util.Format;
import app.util.StudentId;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;

/**
 * 本一覧画面。
 * 登録済みの蔵書を一覧表示し、行を選択するとその本の口コミと貸出履歴を表示する。
 */
public class ListPanel extends JPanel {

    private final Main app;
    private final BookRepository bookRepo;
    private final ReviewRepository reviewRepo;
    private final LendingHistoryRepository historyRepo;
    private final MemberRepository memberRepo;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextArea detailArea = new JTextArea(10, 30);

    public ListPanel(Main app, java.sql.Connection conn) {
        this.app = app;
        this.bookRepo = new BookRepository(conn);
        this.reviewRepo = new ReviewRepository(conn);
        this.historyRepo = new LendingHistoryRepository(conn);
        this.memberRepo = new MemberRepository(conn);

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(header(), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ISBN", "書名", "著者", "状態", "借りてる人", "評価"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetail();
        });

        detailArea.setEditable(false);
        detailArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(table), new JScrollPane(detailArea));
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel title = new JLabel("本の一覧");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton refresh = new JButton("更新");
        refresh.addActionListener(e -> reload());
        JButton back = new JButton("メニューに戻る");
        back.addActionListener(e -> app.show(Main.MENU));
        right.add(refresh);
        right.add(back);
        p.add(title, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    /** 選択された本の口コミと貸出履歴を下部に表示する。 */
    private void showDetail() {
        int row = table.getSelectedRow();
        if (row < 0) { detailArea.setText(""); return; }
        String isbn = (String) tableModel.getValueAt(row, 0);
        StringBuilder sb = new StringBuilder();
        try {
            Optional<Book> book = bookRepo.findByIsbn(isbn);
            book.ifPresent(b -> sb.append("『").append(b.getTitle()).append("』\n"));

            // 口コミ
            sb.append("\n[口コミ] 平均 ")
              .append(Format.stars(reviewRepo.averageRating(isbn))).append("\n");
            List<Review> reviews = reviewRepo.findByIsbn(isbn);
            if (reviews.isEmpty()) {
                sb.append("  まだ口コミはありません\n");
            } else {
                for (Review r : reviews) {
                    String reviewer = nameOf(r.getReviewerId());
                    sb.append("  ").append(Format.stars(java.util.OptionalDouble.of(r.getRating())))
                      .append("  ").append(reviewer)
                      .append("  ").append(r.getComment() == null ? "" : r.getComment())
                      .append("\n");
                }
            }

            // 貸出履歴
            sb.append("\n[貸出履歴]\n");
            List<LendingRecord> history = historyRepo.findByIsbn(isbn);
            if (history.isEmpty()) {
                sb.append("  履歴はありません\n");
            } else {
                for (LendingRecord h : history) {
                    String who = nameOf(h.getBorrowerId());
                    String status;
                    if (h.getReturnedAt() != null) {
                        status = "返却済 (" + shortDate(h.getReturnedAt()) + ")";
                    } else if (h.getDueDate().compareTo(java.time.LocalDate.now().toString()) < 0) {
                        status = "★期限超過★ (期限 " + h.getDueDate() + ")";
                    } else {
                        status = "貸出中 (期限 " + h.getDueDate() + ")";
                    }
                    sb.append("  ").append(shortDate(h.getLentAt()))
                      .append("  ").append(who)
                      .append("  ").append(status).append("\n");
                }
            }
        } catch (Exception ex) {
            sb.append("詳細の取得に失敗しました: ").append(ex.getMessage());
        }
        detailArea.setText(sb.toString());
        detailArea.setCaretPosition(0);
    }

    private String nameOf(String studentId) {
        try {
            return memberRepo.findById(studentId)
                    .map(m -> m.getName())
                    .orElse(studentId);
        } catch (Exception e) {
            return studentId;
        }
    }

    private String shortDate(String isoDateTime) {
        if (isoDateTime == null) return "";
        int t = isoDateTime.indexOf('T');
        return t > 0 ? isoDateTime.substring(0, t) : isoDateTime;
    }

    /** 一覧を最新の状態に更新する。画面遷移時にも呼ばれる。 */
    public void reload() {
        try {
            tableModel.setRowCount(0);
            List<Book> books = bookRepo.findAll();
            for (Book b : books) {
                String status = b.isLent() ? "貸出中" : "在庫あり";
                String borrower = b.isLent() ? nameOf(b.getLentTo()) : "－";
                String stars = Format.stars(reviewRepo.averageRating(b.getIsbn()));
                tableModel.addRow(new Object[]{
                        b.getIsbn(), b.getTitle(), b.getAuthor(), status, borrower, stars});
            }
            detailArea.setText("");
        } catch (Exception ex) {
            detailArea.setText("一覧の取得に失敗しました: " + ex.getMessage());
        }
    }
}
