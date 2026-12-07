package app.ui;

import app.Main;
import app.repository.BookRepository;
import app.repository.LendingHistoryRepository;
import app.repository.MemberRepository;
import app.service.LendingService;
import app.service.LendingService.Result;

import javax.swing.*;
import java.awt.*;

/**
 * 返却画面。ISBNを読み取ると、その本を返却済みにする。
 *
 * UI改良: 入力欄を大型化・画面表示時に自動フォーカス（連続スキャン対応）・
 *         結果を画面下部に大きく緑/赤で表示。
 */
public class ReturnPanel extends JPanel {

    private static final Font INPUT_FONT  = new Font("SansSerif", Font.PLAIN, 24);
    private static final Font LABEL_FONT  = new Font("SansSerif", Font.PLAIN, 16);
    private static final Font RESULT_FONT = new Font("SansSerif", Font.BOLD, 22);

    private static final Color GREEN = new Color(0x1a, 0x7f, 0x37);
    private static final Color RED   = new Color(0xb0, 0x2a, 0x2a);
    private static final Color GRAY  = new Color(0x55, 0x55, 0x55);

    private final Main app;
    private final LendingService service;

    private final JTextField isbnField = new JTextField(13);
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);

    public ReturnPanel(Main app, java.sql.Connection conn) {
        this.app = app;
        BookRepository bookRepo = new BookRepository(conn);
        MemberRepository memberRepo = new MemberRepository(conn);
        LendingHistoryRepository historyRepo = new LendingHistoryRepository(conn);
        this.service = new LendingService(bookRepo, memberRepo, historyRepo);

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(header(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(resultBar(), BorderLayout.SOUTH);

        isbnField.addActionListener(e -> onReturn());
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel title = new JLabel("返却");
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

        isbnField.setFont(INPUT_FONT);

        JLabel l1 = new JLabel("返す本のISBN（読み取り）");
        l1.setFont(LABEL_FONT);
        c.gridx = 0; c.gridy = 0; form.add(l1, c);
        c.gridx = 1; form.add(isbnField, c);
        c.gridx = 2;
        JButton ret = new JButton("返却する");
        ret.setFont(LABEL_FONT);
        ret.addActionListener(e -> onReturn());
        form.add(ret, c);

        c.gridx = 0; c.gridy = 1; c.gridwidth = 3;
        JLabel hint = new JLabel("※ ISBNを読み取ると、その本を返却済みにします");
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

    private void onReturn() {
        String isbn = isbnField.getText() == null ? "" : isbnField.getText().trim();
        if (isbn.isEmpty()) {
            showError("返す本のISBNを読み取ってください");
            return;
        }
        try {
            Result r = service.giveBack(isbn);
            if (r.ok()) {
                showSuccess(r.message());
            } else {
                showError(r.message());
            }
            isbnField.setText("");
            isbnField.requestFocusInWindow();
        } catch (Exception ex) {
            showError("返却に失敗しました: " + ex.getMessage());
        }
    }

    /** 画面遷移時に入力状態をリセットし、入力欄へ自動でフォーカスする。 */
    public void reload() {
        isbnField.setText("");
        message.setText(" ");
        message.setForeground(GRAY);
        SwingUtilities.invokeLater(isbnField::requestFocusInWindow);
    }

    private void showError(String text) {
        message.setForeground(RED);
        message.setText(text);
    }

    private void showSuccess(String text) {
        message.setForeground(GREEN);
        message.setText(text);
    }
}