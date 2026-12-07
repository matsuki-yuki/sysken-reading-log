package app.ui;

import app.Main;

import javax.swing.*;
import java.awt.*;

/**
 * メニュー選択画面。
 * よく使う「貸出」「返却」を大きく前面に、管理系の操作は小さくまとめる（強弱レイアウト）。
 */
public class MenuPanel extends JPanel {

    // 主要操作（貸出・返却）の見た目
    private static final Color PRIMARY_BG   = new Color(0x1f, 0x6f, 0xeb);
    private static final Color PRIMARY_TEXT = Color.WHITE;
    // 管理系ボタンの文字色
    private static final Color SUB_TEXT     = new Color(0x33, 0x33, 0x33);

    public MenuPanel(Main app) {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 40, 30, 40));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("技術書 貸出管理システム");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("操作を選んでください");
        subtitle.setForeground(new Color(0x55, 0x55, 0x55));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(6, 0, 22, 0));

        inner.add(title);
        inner.add(subtitle);

        // --- 主要操作：貸出・返却を大きく横並び ---
        JPanel primaryRow = new JPanel(new GridLayout(1, 2, 16, 0));
        primaryRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        primaryRow.setMaximumSize(new Dimension(480, 120));
        primaryRow.add(primaryButton("貸出", () -> app.show(Main.LEND)));
        primaryRow.add(primaryButton("返却", () -> app.show(Main.RETURN)));
        inner.add(primaryRow);

        inner.add(Box.createVerticalStrut(28));

        // --- 管理系：見出し＋小さめボタンを2列で ---
        JLabel manageLabel = new JLabel("管理");
        manageLabel.setForeground(new Color(0x88, 0x88, 0x88));
        manageLabel.setFont(manageLabel.getFont().deriveFont(12f));
        manageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(manageLabel);
        inner.add(Box.createVerticalStrut(8));

        JPanel manageGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        manageGrid.setAlignmentX(Component.CENTER_ALIGNMENT);
        manageGrid.setMaximumSize(new Dimension(480, 96));
        manageGrid.add(subButton("本を登録する",       () -> app.show(Main.REGISTER)));
        manageGrid.add(subButton("本の一覧を見る",     () -> app.show(Main.LIST)));
        manageGrid.add(subButton("口コミを投稿する",   () -> app.show(Main.REVIEW)));
        manageGrid.add(subButton("メンバーを登録する", () -> app.show(Main.MEMBER)));
        inner.add(manageGrid);

        add(inner);
    }

    /** 主要操作用の大きなボタン。 */
    private JButton primaryButton(String label, Runnable action) {
        JButton b = new JButton(label);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 26f));
        b.setForeground(PRIMARY_TEXT);
        b.setBackground(PRIMARY_BG);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(220, 110));
        b.addActionListener(e -> action.run());
        return b;
    }

    /** 管理系用の小さめボタン。 */
    private JButton subButton(String label, Runnable action) {
        JButton b = new JButton(label);
        b.setForeground(SUB_TEXT);
        b.setFont(b.getFont().deriveFont(13f));
        b.setFocusPainted(false);
        b.addActionListener(e -> action.run());
        return b;
    }
}