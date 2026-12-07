package app.ui;

import app.Main;
import app.model.Book;
import app.model.Member;
import app.model.Review;
import app.repository.BookRepository;
import app.repository.MemberRepository;
import app.repository.ReviewRepository;
import app.util.StudentId;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 口コミ画面。
 * 学籍番号と本を照会し、星評価（1〜5）とコメントを投稿する。
 * 1人1件で、投稿済みの本に再投稿すると上書きされる。
 */
public class ReviewPanel extends JPanel {

    private final Main app;
    private final MemberRepository memberRepo;
    private final BookRepository bookRepo;
    private final ReviewRepository reviewRepo;

    private final JTextField idField = new JTextField(10);
    private final JLabel nameLabel = new JLabel(" ");
    private final JTextField isbnField = new JTextField(13);
    private final JLabel titleLabel = new JLabel(" ");
    private final JLabel postedLabel = new JLabel(" ");
    private final JComboBox<Integer> ratingBox =
            new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
    private final JTextArea commentArea = new JTextArea(4, 24);
    private final JLabel message = new JLabel(" ");

    public ReviewPanel(Main app, java.sql.Connection conn) {
        this.app = app;
        this.memberRepo = new MemberRepository(conn);
        this.bookRepo = new BookRepository(conn);
        this.reviewRepo = new ReviewRepository(conn);

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(header(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);

        idField.addActionListener(e -> lookupName());
        isbnField.addActionListener(e -> lookupBook());
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel title = new JLabel("口コミ投稿");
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

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("① 学籍番号"), c);
        c.gridx = 1; form.add(idField, c);
        c.gridx = 2; nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD));
        form.add(nameLabel, c);

        c.gridx = 0; c.gridy = 1; form.add(new JLabel("② 本のISBN（読み取り）"), c);
        c.gridx = 1; form.add(isbnField, c);
        c.gridx = 2; form.add(titleLabel, c);

        c.gridx = 1; c.gridy = 2; c.gridwidth = 2;
        postedLabel.setForeground(new Color(0xc0, 0x7a, 0x00));
        form.add(postedLabel, c);
        c.gridwidth = 1;

        c.gridx = 0; c.gridy = 3; form.add(new JLabel("③ 星評価"), c);
        c.gridx = 1; form.add(ratingBox, c);

        c.gridx = 0; c.gridy = 4; c.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("④ コメント"), c);
        c.gridx = 1; c.gridwidth = 2;
        commentArea.setLineWrap(true);
        form.add(new JScrollPane(commentArea), c);
        c.gridwidth = 1; c.anchor = GridBagConstraints.WEST;

        c.gridx = 1; c.gridy = 5;
        JButton post = new JButton("投稿する");
        post.addActionListener(e -> onPost());
        form.add(post, c);

        c.gridx = 0; c.gridy = 6; c.gridwidth = 3;
        form.add(message, c);

        return form;
    }

    private void lookupName() {
        String id = StudentId.normalize(idField.getText());
        idField.setText(id);
        if (!StudentId.isValid(id)) {
            nameLabel.setForeground(new Color(0xb0, 0x2a, 0x2a));
            nameLabel.setText("形式が不正です");
            return;
        }
        try {
            Optional<Member> m = memberRepo.findById(id);
            if (m.isPresent()) {
                nameLabel.setForeground(new Color(0x1a, 0x7f, 0x37));
                nameLabel.setText(m.get().getName() + " さん");
                isbnField.requestFocusInWindow();
            } else {
                nameLabel.setForeground(new Color(0xb0, 0x2a, 0x2a));
                nameLabel.setText("未登録の学籍番号です");
            }
        } catch (Exception ex) {
            showError("照会に失敗しました: " + ex.getMessage());
        }
    }

    private void lookupBook() {
        String isbn = isbnField.getText() == null ? "" : isbnField.getText().trim();
        String id = StudentId.normalize(idField.getText());
        try {
            Optional<Book> b = bookRepo.findByIsbn(isbn);
            if (b.isEmpty()) {
                titleLabel.setForeground(new Color(0xb0, 0x2a, 0x2a));
                titleLabel.setText("未登録の本です");
                postedLabel.setText(" ");
                return;
            }
            titleLabel.setForeground(new Color(0x33, 0x33, 0x33));
            titleLabel.setText("「" + b.get().getTitle() + "」");

            // 投稿済みなら上書きになる旨を表示し、既存内容を初期表示
            if (StudentId.isValid(id) && reviewRepo.hasPosted(isbn, id)) {
                for (Review r : reviewRepo.findByIsbn(isbn)) {
                    if (r.getReviewerId().equals(id)) {
                        ratingBox.setSelectedItem(r.getRating());
                        commentArea.setText(r.getComment());
                        break;
                    }
                }
                postedLabel.setText("この本には投稿済みです。投稿すると上書きされます");
            } else {
                postedLabel.setText(" ");
            }
        } catch (Exception ex) {
            showError("照会に失敗しました: " + ex.getMessage());
        }
    }

    private void onPost() {
        String id = StudentId.normalize(idField.getText());
        String isbn = isbnField.getText() == null ? "" : isbnField.getText().trim();
        Integer rating = (Integer) ratingBox.getSelectedItem();
        String comment = commentArea.getText();

        if (!StudentId.isValid(id)) {
            showError("学籍番号を正しく入力してください");
            return;
        }
        try {
            if (memberRepo.findById(id).isEmpty()) {
                showError("未登録の学籍番号です");
                return;
            }
            if (bookRepo.findByIsbn(isbn).isEmpty()) {
                showError("未登録の本です。先に本を登録してください");
                return;
            }
            boolean wasPosted = reviewRepo.hasPosted(isbn, id);
            reviewRepo.post(new Review(0, isbn, id,
                    rating == null ? 0 : rating, comment,
                    LocalDateTime.now().toString()));
            showSuccess(wasPosted ? "口コミを更新しました" : "投稿しました");
            clearInputs();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError("投稿に失敗しました: " + ex.getMessage());
        }
    }

    private void clearInputs() {
        isbnField.setText("");
        titleLabel.setText(" ");
        postedLabel.setText(" ");
        commentArea.setText("");
        ratingBox.setSelectedIndex(0);
    }

    public void reload() {
        idField.setText("");
        nameLabel.setText(" ");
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
}
