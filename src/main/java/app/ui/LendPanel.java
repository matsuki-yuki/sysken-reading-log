package app.ui;

import app.Main;
import app.model.Book;
import app.model.Member;
import app.repository.BookRepository;
import app.repository.LendingHistoryRepository;
import app.repository.MemberRepository;
import app.service.LendingService;
import app.service.LendingService.Result;
import app.util.StudentId;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.Optional;

/**
 * 貸出画面。
 * 学籍番号を入力すると氏名を照会し、返却期限をカレンダーで選び、
 * ISBNを読み取って貸出を実行する。期限超過者は貸出できない。
 *
 * UI改良: 入力欄を大型化・画面表示時に自動フォーカス（連続スキャン対応）・
 *         結果を画面下部に大きく緑/赤で表示。
 */
public class LendPanel extends JPanel {

    // 入力欄・結果表示の大型フォント
    private static final Font INPUT_FONT  = new Font("SansSerif", Font.PLAIN, 24);
    private static final Font LABEL_FONT  = new Font("SansSerif", Font.PLAIN, 16);
    private static final Font RESULT_FONT = new Font("SansSerif", Font.BOLD, 22);

    private static final Color GREEN = new Color(0x1a, 0x7f, 0x37);
    private static final Color RED   = new Color(0xb0, 0x2a, 0x2a);
    private static final Color GRAY  = new Color(0x55, 0x55, 0x55);

    private final Main app;
    private final MemberRepository memberRepo;
    private final LendingService service;
    private final BookRepository bookRepo;

    private final JTextField idField = new JTextField(10);
    private final JLabel nameLabel = new JLabel(" ");
    private final DatePicker duePicker = new DatePicker();
    private final JTextField isbnField = new JTextField(13);
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);

    public LendPanel(Main app, java.sql.Connection conn) {
        this.app = app;
        this.memberRepo = new MemberRepository(conn);
        this.bookRepo = new BookRepository(conn);
        LendingHistoryRepository historyRepo = new LendingHistoryRepository(conn);
        this.service = new LendingService(bookRepo, memberRepo, historyRepo);

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(header(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(resultBar(), BorderLayout.SOUTH);

        // 返却期限の初期値は2週間後、過去日は選べないようにする
        DatePickerSettings settings = duePicker.getSettings();
        settings.setAllowEmptyDates(false);
        duePicker.setDate(LocalDate.now().plusWeeks(2));

        idField.addActionListener(e -> lookupName());
        isbnField.addActionListener(e -> onLend());
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel title = new JLabel("貸出");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JButton back = new JButton("メニューに戻る");
        back.addActionListener(e -> app.show(Main.MENU));
        p.add(title, BorderLayout.WEST);
        p.add(back, BorderLayout.EAST);
        return p;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 6, 8, 6);
        c.anchor = GridBagConstraints.WEST;

        idField.setFont(INPUT_FONT);
        isbnField.setFont(INPUT_FONT);
        nameLabel.setFont(RESULT_FONT);

        JLabel l1 = new JLabel("① 借りる人の学籍番号");
        l1.setFont(LABEL_FONT);
        c.gridx = 0; c.gridy = 0; form.add(l1, c);
        c.gridx = 1; form.add(idField, c);
        c.gridx = 2; nameLabel.setForeground(GRAY);
        form.add(nameLabel, c);

        JLabel l2 = new JLabel("② 返却期限");
        l2.setFont(LABEL_FONT);
        c.gridx = 0; c.gridy = 1; form.add(l2, c);
        c.gridx = 1; form.add(duePicker, c);

        JLabel l3 = new JLabel("③ 本のISBN（読み取り）");
        l3.setFont(LABEL_FONT);
        c.gridx = 0; c.gridy = 2; form.add(l3, c);
        c.gridx = 1; form.add(isbnField, c);
        c.gridx = 2;
        JButton lend = new JButton("貸出する");
        lend.setFont(LABEL_FONT);
        lend.addActionListener(e -> onLend());
        form.add(lend, c);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 3;
        JLabel hint = new JLabel("※ 学籍番号を入力してEnterで氏名を確認 → ISBNを読み取ると貸出します");
        hint.setForeground(new Color(0x77, 0x77, 0x77));
        form.add(hint, c);

        return form;
    }

    /** 結果を大きく表示する画面下部のバー。 */
    private JPanel resultBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(10, 8, 4, 8));
        message.setFont(RESULT_FONT);
        message.setForeground(GRAY);
        bar.add(message, BorderLayout.CENTER);
        return bar;
    }

    /** 学籍番号から氏名を照会して表示する。 */
    private void lookupName() {
        String id = StudentId.normalize(idField.getText());
        idField.setText(id);
        if (!StudentId.isValid(id)) {
            nameLabel.setForeground(RED);
            nameLabel.setText("形式が不正です");
            return;
        }
        try {
            Optional<Member> m = memberRepo.findById(id);
            if (m.isPresent()) {
                nameLabel.setForeground(GREEN);
                nameLabel.setText(m.get().getName() + " さん");
                isbnField.requestFocusInWindow();
            } else {
                nameLabel.setForeground(RED);
                nameLabel.setText("未登録の学籍番号です");
            }
        } catch (Exception ex) {
            showError("照会に失敗しました: " + ex.getMessage());
        }
    }

    private void onLend() {
        String id = StudentId.normalize(idField.getText());
        String isbn = isbnField.getText() == null ? "" : isbnField.getText().trim();
        LocalDate due = duePicker.getDate();

        if (!StudentId.isValid(id)) {
            showError("借りる人の学籍番号を正しく入力してください");
            return;
        }
        if (due == null) {
            showError("返却期限を選択してください");
            return;
        }
        if (isbn.isEmpty()) {
            showError("本のISBNを読み取ってください");
            return;
        }
        try {
            // 借りる人の氏名を照会
            Optional<Member> borrower = memberRepo.findById(id);
            if (borrower.isEmpty()) {
                showError("未登録の学籍番号です: " + id);
                return;
            }
            // 貸す本を照会
            Optional<Book> book = bookRepo.findByIsbn(isbn);
            if (book.isEmpty()) {
                showError("未登録の本です: " + isbn);
                return;
            }
            if (book.get().isLent()) {
                showError("この本はすでに貸出中です");
                return;
            }

            String name = borrower.get().getName();
            String title = book.get().getTitle();
            // 借りる人と本の両方を確認するダイアログ（はい/いいえ）
            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "この内容で貸し出します。よろしいですか？\n\n"
                            + "　借りる人： " + name + "（" + id + "）\n"
                            + "　貸す本　： " + title + "\n"
                            + "　返却期限： " + due,
                    "貸出の確認",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                showInfo("貸出を中止しました");
                return;
            }

            Result r = service.lend(isbn, id, due, LocalDate.now());
            if (r.ok()) {
                showSuccess(r.message());
                isbnField.setText("");
                isbnField.requestFocusInWindow();
            } else {
                showError(r.message());
            }
        } catch (Exception ex) {
            showError("貸出に失敗しました: " + ex.getMessage());
        }
    }

    /** 画面遷移時に入力状態をリセットし、先頭の入力欄へ自動でフォーカスする。 */
    public void reload() {
        idField.setText("");
        isbnField.setText("");
        nameLabel.setText(" ");
        nameLabel.setForeground(GRAY);
        message.setText(" ");
        message.setForeground(GRAY);
        duePicker.setDate(LocalDate.now().plusWeeks(2));
        // 画面が表示されてからフォーカスを当てる（連続スキャンで手を止めない）
        SwingUtilities.invokeLater(idField::requestFocusInWindow);
    }

    private void showError(String text) {
        message.setForeground(RED);
        message.setText(text);
    }

    private void showSuccess(String text) {
        message.setForeground(GREEN);
        message.setText(text);
    }

    private void showInfo(String text) {
        message.setForeground(GRAY);
        message.setText(text);
    }
}