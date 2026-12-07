package app.ui;

import app.Main;
import app.model.Member;
import app.repository.MemberRepository;
import app.util.StudentId;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * メンバー登録画面。
 * 学籍番号と氏名を入力して登録し、登録済みメンバーを一覧表示する。
 */
public class MemberPanel extends JPanel {

    private final Main app;
    private final MemberRepository repo;

    private final JTextField idField = new JTextField(10);
    private final JTextField nameField = new JTextField(14);
    private final JLabel majorLabel = new JLabel(" ");
    private final JLabel message = new JLabel(" ");
    private final DefaultTableModel tableModel;

    public MemberPanel(Main app, java.sql.Connection conn) {
        this.app = app;
        this.repo = new MemberRepository(conn);

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 上部: タイトルと戻る
        add(header("メンバー登録"), BorderLayout.NORTH);

        // 中央: 入力フォーム＋一覧
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.add(buildForm(), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"学籍番号", "氏名", "専攻"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // 学籍番号を打つたびに専攻を表示
        idField.addCaretListener(e -> updateMajorPreview());
    }

    private JPanel header(String titleText) {
        JPanel p = new JPanel(new BorderLayout());
        JLabel title = new JLabel(titleText);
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
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("学籍番号（例: K25000）"), c);
        c.gridx = 1;
        form.add(idField, c);
        c.gridx = 2;
        form.add(majorLabel, c);

        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("氏名"), c);
        c.gridx = 1;
        form.add(nameField, c);

        c.gridx = 1; c.gridy = 2;
        JButton register = new JButton("登録する");
        register.addActionListener(e -> onRegister());
        form.add(register, c);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 3;
        message.setForeground(new Color(0x1a, 0x7f, 0x37));
        form.add(message, c);

        return form;
    }

    /** 学籍番号入力中に専攻名をプレビュー表示する。 */
    private void updateMajorPreview() {
        String raw = idField.getText();
        if (raw == null || raw.isBlank()) {
            majorLabel.setText(" ");
            return;
        }
        var major = StudentId.majorOf(raw);
        if (major.isPresent()) {
            majorLabel.setForeground(new Color(0x33, 0x33, 0x33));
            majorLabel.setText("→ " + major.get());
        } else {
            majorLabel.setForeground(new Color(0xb0, 0x2a, 0x2a));
            majorLabel.setText("→ 学籍番号の形式が正しくありません");
        }
    }

    private void onRegister() {
        String id = StudentId.normalize(idField.getText());
        String name = nameField.getText() == null ? "" : nameField.getText().trim();

        if (!StudentId.isValid(id)) {
            showError("学籍番号の形式が正しくありません（専攻記号＋数字5桁）");
            return;
        }
        if (name.isEmpty()) {
            showError("氏名を入力してください");
            return;
        }
        try {
            if (repo.findById(id).isPresent()) {
                showError("その学籍番号はすでに登録されています: " + id);
                return;
            }
            repo.add(new Member(id, name, LocalDateTime.now().toString()));
            showSuccess("登録しました: " + id + " " + name);
            idField.setText("");
            nameField.setText("");
            majorLabel.setText(" ");
            reload();
            idField.requestFocusInWindow();
        } catch (Exception ex) {
            showError("登録に失敗しました: " + ex.getMessage());
        }
    }

    /** 一覧を最新の状態に更新する。画面遷移時にも呼ばれる。 */
    public void reload() {
        try {
            tableModel.setRowCount(0);
            List<Member> members = repo.findAll();
            for (Member m : members) {
                String major = StudentId.majorOf(m.getStudentId()).orElse("－");
                tableModel.addRow(new Object[]{m.getStudentId(), m.getName(), major});
            }
        } catch (Exception ex) {
            showError("一覧の取得に失敗しました: " + ex.getMessage());
        }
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
