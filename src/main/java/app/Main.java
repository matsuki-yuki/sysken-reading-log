package app;

import app.repository.Database;
import app.ui.*;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

/**
 * アプリケーションのエントリポイント。
 * 1つのウィンドウ内で CardLayout により各画面（パネル）を切り替える。
 */
public class Main {

    public static final String MENU = "menu";
    public static final String REGISTER = "register";
    public static final String LEND = "lend";
    public static final String RETURN = "return";
    public static final String REVIEW = "review";
    public static final String LIST = "list";
    public static final String MEMBER = "member";

    private final JFrame frame;
    private final JPanel cards;
    private final CardLayout cardLayout;

    private final RegisterPanel registerPanel;
    private final LendPanel lendPanel;
    private final ReturnPanel returnPanel;
    private final ReviewPanel reviewPanel;
    private final ListPanel listPanel;
    private final MemberPanel memberPanel;

    public Main(Connection conn) {
        frame = new JFrame("技術書 貸出管理システム");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(760, 560);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        MenuPanel menuPanel = new MenuPanel(this);
        registerPanel = new RegisterPanel(this, conn);
        lendPanel = new LendPanel(this, conn);
        returnPanel = new ReturnPanel(this, conn);
        reviewPanel = new ReviewPanel(this, conn);
        listPanel = new ListPanel(this, conn);
        memberPanel = new MemberPanel(this, conn);

        cards.add(menuPanel, MENU);
        cards.add(registerPanel, REGISTER);
        cards.add(lendPanel, LEND);
        cards.add(returnPanel, RETURN);
        cards.add(reviewPanel, REVIEW);
        cards.add(listPanel, LIST);
        cards.add(memberPanel, MEMBER);

        frame.add(cards);
        show(MENU);
    }

    /** 指定した画面へ切り替える。遷移時に各画面の再読み込みを呼ぶ。 */
    public void show(String name) {
        switch (name) {
            case REGISTER -> registerPanel.reload();
            case LEND -> lendPanel.reload();
            case RETURN -> returnPanel.reload();
            case REVIEW -> reviewPanel.reload();
            case LIST -> listPanel.reload();
            case MEMBER -> memberPanel.reload();
            default -> { /* メニューは再読み込み不要 */ }
        }
        cardLayout.show(cards, name);
    }

    public void setVisible() {
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        Database db = new Database("books.db");
        final Connection conn;
        try {
            conn = db.getConnection();
            db.initialize(conn);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "データベースの初期化に失敗しました: " + e.getMessage(),
                    "起動エラー", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new Main(conn).setVisible());
    }
}
