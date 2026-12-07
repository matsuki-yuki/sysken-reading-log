package app.ui;

import app.Main;
import app.api.BookApiClient;
import app.api.BookApiClient.BookInfo;
import app.model.Book;
import app.repository.BookRepository;
import app.util.Format;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 本の登録画面。
 * ISBNを読み取ると OpenBD API から書名・著者を非同期取得して欄に表示し、
 * 登録できる。API取得に失敗・該当なしの場合は手入力で登録できる。
 */
public class RegisterPanel extends JPanel {

    private final Main app;
    private final BookRepository bookRepo;
    private final BookApiClient apiClient = new BookApiClient();

    private final JTextField isbnField = new JTextField(13);
    private final JTextField titleField = new JTextField(18);
    private final JTextField authorField = new JTextField(14);
    private final JButton fetchButton = new JButton("書名を取得");
    private final JButton registerButton = new JButton("登録する");
    private final JLabel message = new JLabel(" ");

    public RegisterPanel(Main app, java.sql.Connection conn) {
        this.app = app;
        this.bookRepo = new BookRepository(conn);

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(header(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);

        isbnField.addActionListener(e -> onFetch());
        fetchButton.addActionListener(e -> onFetch());
        registerButton.addActionListener(e -> onRegister());
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel title = new JLabel("本の登録");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        JButton back = new JButton("メニューに戻る");
        back.addActionListener(e -> app.show(Main.MENU));
        p.add(title, BorderLayout.WEST);
        p.add(back, BorderLayout.EAST);
        return p;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("ISBN（読み取り）"), c);
        c.gridx = 1; form.add(isbnField, c);
        c.gridx = 2; form.add(fetchButton, c);

        c.gridx = 0; c.gridy = 1; form.add(new JLabel("書名"), c);
        c.gridx = 1; form.add(titleField, c);

        c.gridx = 0; c.gridy = 2; form.add(new JLabel("著者"), c);
        c.gridx = 1; form.add(authorField, c);

        c.gridx = 1; c.gridy = 3; form.add(registerButton, c);

        c.gridx = 0; c.gridy = 4; c.gridwidth = 3;
        form.add(message, c);

        c.gridy = 5;
        JLabel hint = new JLabel("※ ISBNを読み取ると書名を自動取得します。取得できない場合は手入力できます");
        hint.setForeground(new Color(0x77, 0x77, 0x77));
        form.add(hint, c);

        return form;
    }

    /** OpenBD APIから書名・著者を非同期取得する。 */
    private void onFetch() {
        String isbn = isbnField.getText() == null ? "" : isbnField.getText().trim();
        if (!Format.isValidIsbn(isbn)) {
            showError("ISBNは13桁の半角数字で入力してください");
            return;
        }
        setBusy(true);
        showInfo("取得中…");

        // SwingWorkerでバックグラウンド通信（EDTをブロックしない）
        new SwingWorker<Optional<BookInfo>, Void>() {
            private String error = null;

            @Override
            protected Optional<BookInfo> doInBackground() {
                try {
                    return apiClient.fetchByIsbn(isbn);
                } catch (Exception ex) {
                    error = ex.getMessage();
                    return Optional.empty();
                }
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    Optional<BookInfo> info = get();
                    if (info.isPresent()) {
                        titleField.setText(info.get().title());
                        authorField.setText(info.get().author());
                        showSuccess("書名を取得しました。内容を確認して登録してください");
                    } else if (error != null) {
                        showError("オフラインまたは通信エラーのため取得できません。手入力で登録できます");
                    } else {
                        showError("書籍情報が見つかりませんでした。手入力で登録できます");
                    }
                } catch (Exception ex) {
                    showError("取得に失敗しました: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void onRegister() {
        String isbn = isbnField.getText() == null ? "" : isbnField.getText().trim();
        String title = titleField.getText() == null ? "" : titleField.getText().trim();
        String author = authorField.getText() == null ? "" : authorField.getText().trim();

        if (!Format.isValidIsbn(isbn)) {
            showError("ISBNは13桁の半角数字で入力してください");
            return;
        }
        if (title.isEmpty()) {
            showError("書名を入力してください（自動取得できない場合は手入力）");
            return;
        }
        try {
            if (bookRepo.findByIsbn(isbn).isPresent()) {
                showError("そのISBNはすでに登録されています");
                return;
            }
            bookRepo.add(new Book(isbn, title, author, false, null,
                    LocalDateTime.now().toString()));
            showSuccess("登録しました: " + title);
            clearInputs();
            isbnField.requestFocusInWindow();
        } catch (Exception ex) {
            showError("登録に失敗しました: " + ex.getMessage());
        }
    }

    private void setBusy(boolean busy) {
        isbnField.setEnabled(!busy);
        fetchButton.setEnabled(!busy);
        registerButton.setEnabled(!busy);
    }

    private void clearInputs() {
        isbnField.setText("");
        titleField.setText("");
        authorField.setText("");
    }

    public void reload() {
        clearInputs();
        message.setText(" ");
    }

    private void showError(String text) {
        message.setForeground(new Color(0xb0, 0x2a, 0x2a));
        message.setText(text);
    }

    private void showSuccess(String text) {
        message.setForeground(new Color(0x1a, 0x7f, 0x37));
        message.setText(text);
    }

    private void showInfo(String text) {
        message.setForeground(new Color(0x55, 0x55, 0x55));
        message.setText(text);
    }
}
