package ui;

import dao.ExcelWriter;
import service.AccountService;
import service.CustomerService;
import service.TransferService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

public class EclipseBankApp extends JFrame {

    // ===== 컬러 팔레트 (시안 기준) =====
    private final Color COLOR_BG = new Color(245, 246, 248);
    private final Color COLOR_PRIMARY = new Color(0, 86, 179);
    private final Color COLOR_PRIMARY_DARK = new Color(0, 66, 143);
    private final Color COLOR_CARD = Color.WHITE;
    private final Color COLOR_TEXT_DARK = new Color(33, 37, 41);
    private final Color COLOR_TEXT_GRAY = new Color(134, 142, 150);
    private final Color COLOR_BORDER = new Color(226, 229, 233);
    private final Color COLOR_TAB_BG = new Color(241, 243, 245);

    // ===== 폰트 =====
    private final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    private final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 16);
    private final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 14);
    private final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    private final Font FONT_NAV = new Font("SansSerif", Font.PLAIN, 11);

    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private JTextArea consoleArea;
    private String currentCard = "HOME";

    // 하단 네비 버튼들 (활성 상태 표시용)
    private final List<NavButtonRefs> navButtons = new ArrayList<>();

    // 입출금 화면 탭 상태 (true = 입금)
    private boolean isDepositTabSelected = true;
    private RoundedButton depositTabBtn, withdrawTabBtn, dwSubmitBtn;

    // 서비스 클래스
    private CustomerService customerService;
    private AccountService accountService;
    private TransferService transferService;

    public EclipseBankApp() {
        // 1. 서비스 초기화
        new ExcelWriter().initExcelFile();
        customerService = new CustomerService();
        accountService = new AccountService();
        transferService = new TransferService();

        // 2. 윈도우 설정
        setTitle("Eclipse Bank");
        setSize(400, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG);

        // 3. 중앙 콘텐츠 영역 (CardLayout)
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(COLOR_BG);

        mainContentPanel.add(createHomeScreen(), "HOME");
        mainContentPanel.add(createAccountScreen(), "ACCOUNT");
        mainContentPanel.add(createTransferScreen(), "TRANSFER");
        mainContentPanel.add(createDepositWithdrawScreen(), "DEPOSIT");

        // 4. 하단 네비게이션 바 등록
        add(mainContentPanel, BorderLayout.CENTER);
        add(createBottomNavBar(), BorderLayout.SOUTH);

        // 5. 콘솔 출력 가로채기
        redirectSystemStreams();
        System.out.println("=== Eclipse Bank 시스템 시작 ===\n원하시는 업무를 선택해 주세요.\n");

        showCard("HOME");
    }

    private void showCard(String name) {
        currentCard = name;
        cardLayout.show(mainContentPanel, name);
        updateNavHighlight();
    }

    // ==========================================
    // 1. 홈 화면 (실행 결과 콘솔 & 단축 기능)
    // ==========================================
    private JPanel createHomeScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 상단 헤더
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_BG);
        header.setMaximumSize(new Dimension(400, 50));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel logo = new JLabel("🔵 Eclipse Bank");
        logo.setFont(FONT_TITLE);
        logo.setForeground(COLOR_PRIMARY);
        header.add(logo, BorderLayout.WEST);

        // 퀵 액션 카드 (원형 아이콘 + 라벨, 시안 스타일)
        JPanel actionGrid = new JPanel(new GridLayout(1, 4, 8, 0));
        actionGrid.setBackground(COLOR_BG);
        actionGrid.setMaximumSize(new Dimension(400, 90));
        actionGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionGrid.setBorder(new EmptyBorder(20, 0, 20, 0));

        actionGrid.add(createIconAction("user", "고객 등록", e -> {
            String name = showInputDialog("고객 이름:");
            if (name == null || name.isEmpty()) return;
            String contact = showInputDialog("연락처:");
            if (contact == null || contact.isEmpty()) return;
            System.out.println("\n▶ [고객 신규 등록]");
            customerService.registerCustomer(name, contact);
        }));

        actionGrid.add(createIconAction("plus", "계좌 개설", e -> openNewAccountDialog()));

        actionGrid.add(createIconAction("list", "내역 조회", e -> {
            String accId = showInputDialog("내역을 조회할 계좌번호:");
            if (accId == null || accId.isEmpty()) return;
            System.out.println("\n▶ [거래 내역 조회]");
            accountService.printTransactionHistory(accId);
        }));

        actionGrid.add(createIconAction("trash", "화면 지우기", e ->
                consoleArea.setText("=== 화면이 초기화 되었습니다 ===\n\n")));

        // 콘솔(결과 출력) 영역 - 시안의 "최근 거래" 카드 자리에 실제 실행 로그를 카드 형태로 배치
        JLabel consoleTitle = new JLabel("시스템 실행 결과");
        consoleTitle.setFont(FONT_SUBTITLE);
        consoleTitle.setForeground(COLOR_TEXT_DARK);
        consoleTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        consoleTitle.setBorder(new EmptyBorder(0, 4, 8, 0));

        consoleArea = new JTextArea();
        consoleArea.setEditable(false);
        consoleArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        consoleArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        consoleArea.setBackground(COLOR_CARD);

        RoundedPanel consoleCard = new RoundedPanel(16, COLOR_CARD);
        consoleCard.setLayout(new BorderLayout());
        consoleCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        consoleCard.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));

        JScrollPane scrollPane = new JScrollPane(consoleArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD);
        consoleCard.add(scrollPane, BorderLayout.CENTER);

        panel.add(header);
        panel.add(actionGrid);
        panel.add(consoleTitle);
        panel.add(consoleCard);

        return panel;
    }

    private void openNewAccountDialog() {
        String ownerContact = showInputDialog("소유주 연락처 (등록된 연락처, 예: 010-1234-5678):");
        if (ownerContact == null || ownerContact.isEmpty()) return;
        String accId = showInputDialog("희망 계좌번호 (예: 100-1234-56):");
        if (accId == null || accId.isEmpty()) return;
        System.out.println("\n▶ [신규 계좌 개설]");
        accountService.createAccount(ownerContact, accId);
    }

    // ==========================================
    // 2. 계좌 조회 화면
    // ==========================================
    private JPanel createAccountScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(COLOR_BG);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.setMaximumSize(new Dimension(400, 40));

        JLabel title = new JLabel("계좌 조회");
        title.setFont(FONT_TITLE);
        title.setForeground(COLOR_TEXT_DARK);
        titleRow.add(title, BorderLayout.WEST);

        RoundedButton newAccBtn = new RoundedButton("새 계좌개설", 18);
        newAccBtn.setFont(FONT_SMALL);
        newAccBtn.setBackground(COLOR_PRIMARY);
        newAccBtn.setForeground(Color.WHITE);
        newAccBtn.setPreferredSize(new Dimension(100, 32));
        newAccBtn.addActionListener(e -> openNewAccountDialog());
        titleRow.add(newAccBtn, BorderLayout.EAST);

        JTextField accField = new JTextField();
        JPanel inputCard = createInputCard("조회할 계좌번호", accField);

        RoundedButton btnSubmit = createSubmitButton("잔액 조회하기");
        btnSubmit.addActionListener(e -> {
            String accId = accField.getText().trim();
            if (accId.isEmpty()) return;
            System.out.println("\n▶ [잔액 조회]");
            accountService.printAccountInfo(accId);
            accField.setText("");
            showCard("HOME"); // 결과 확인을 위해 홈으로 이동
        });

        panel.add(titleRow);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        panel.add(inputCard);
        panel.add(Box.createVerticalGlue());
        panel.add(btnSubmit);

        return panel;
    }

    // ==========================================
    // 3. 타 계좌 이체 화면
    // ==========================================
    private JPanel createTransferScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("계좌 이체");
        title.setFont(FONT_TITLE);
        title.setForeground(COLOR_TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField fromAccField = new JTextField();
        JPanel fromCard = createInputCard("❶ 출금(내) 계좌번호", fromAccField);

        JTextField toAccField = new JTextField();
        JPanel toCard = createInputCard("❷ 입금(상대) 계좌번호", toAccField);

        JTextField amtField = new JTextField();
        JPanel amtCard = createInputCard("❸ 이체 금액 (원)", amtField);

        RoundedButton btnSubmit = createSubmitButton("이체하기");
        btnSubmit.addActionListener(e -> {
            String fromAcc = fromAccField.getText().trim();
            String toAcc = toAccField.getText().trim();
            String amtStr = amtField.getText().trim().replaceAll("(?!^-)[^0-9]", "");

            if (fromAcc.isEmpty() || toAcc.isEmpty() || amtStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "모든 정보를 입력해주세요.");
                return;
            }

            try {
                long amount = Long.parseLong(amtStr);
                System.out.println("\n▶ [타 계좌 이체]");
                transferService.transfer(fromAcc, toAcc, amount);
                fromAccField.setText("");
                toAccField.setText("");
                amtField.setText("");
                showCard("HOME");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "금액이 올바르지 않습니다.");
            }
        });

        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(fromCard);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(toCard);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(amtCard);
        panel.add(Box.createVerticalGlue());
        panel.add(btnSubmit);

        return panel;
    }

    // ==========================================
    // 4. 입금 및 출금 화면 (탭 토글 스타일)
    // ==========================================
    private JPanel createDepositWithdrawScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("입출금");
        title.setFont(FONT_TITLE);
        title.setForeground(COLOR_TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 탭 토글 (입금 / 출금)
        RoundedPanel tabWrap = new RoundedPanel(14, COLOR_TAB_BG);
        tabWrap.setLayout(new GridLayout(1, 2, 4, 4));
        tabWrap.setBorder(new EmptyBorder(4, 4, 4, 4));
        tabWrap.setMaximumSize(new Dimension(400, 46));
        tabWrap.setAlignmentX(Component.LEFT_ALIGNMENT);

        depositTabBtn = new RoundedButton("입금", 10);
        withdrawTabBtn = new RoundedButton("출금", 10);
        depositTabBtn.setFont(FONT_SUBTITLE);
        withdrawTabBtn.setFont(FONT_SUBTITLE);
        tabWrap.add(depositTabBtn);
        tabWrap.add(withdrawTabBtn);

        JTextField accField = new JTextField();
        JPanel accCard = createInputCard("대상 계좌번호", accField);

        JTextField amtField = new JTextField();
        JPanel amtCard = createInputCard("금액 (원)", amtField);

        dwSubmitBtn = createSubmitButton("입금하기");

        depositTabBtn.addActionListener(e -> {
            isDepositTabSelected = true;
            updateDepositTabStyle();
        });
        withdrawTabBtn.addActionListener(e -> {
            isDepositTabSelected = false;
            updateDepositTabStyle();
        });
        updateDepositTabStyle();

        dwSubmitBtn.addActionListener(e -> {
            String accId = accField.getText().trim();
            String amtStr = amtField.getText().trim().replaceAll("(?!^-)[^0-9]", "");

            if (accId.isEmpty() || amtStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "계좌번호와 금액을 입력해주세요.");
                return;
            }

            try {
                long amount = Long.parseLong(amtStr);
                System.out.println("\n▶ [" + (isDepositTabSelected ? "입금 처리" : "출금 처리") + "]");
                if (isDepositTabSelected) {
                    transferService.deposit(accId, amount);
                } else {
                    transferService.withdraw(accId, amount);
                }

                accField.setText("");
                amtField.setText("");
                showCard("HOME");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "금액이 올바르지 않습니다.");
            }
        });

        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(tabWrap);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(accCard);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(amtCard);
        panel.add(Box.createVerticalGlue());
        panel.add(dwSubmitBtn);

        return panel;
    }

    private void updateDepositTabStyle() {
        if (isDepositTabSelected) {
            depositTabBtn.setBackground(COLOR_PRIMARY);
            depositTabBtn.setForeground(Color.WHITE);
            withdrawTabBtn.setBackground(COLOR_TAB_BG);
            withdrawTabBtn.setForeground(COLOR_TEXT_GRAY);
            dwSubmitBtn.setText("입금하기");
        } else {
            withdrawTabBtn.setBackground(COLOR_PRIMARY);
            withdrawTabBtn.setForeground(Color.WHITE);
            depositTabBtn.setBackground(COLOR_TAB_BG);
            depositTabBtn.setForeground(COLOR_TEXT_GRAY);
            dwSubmitBtn.setText("출금하기");
        }
        depositTabBtn.repaint();
        withdrawTabBtn.repaint();
    }

    // ==========================================
    // UI 공통 헬퍼 메서드 모음
    // ==========================================

    private String showInputDialog(String message) {
        return JOptionPane.showInputDialog(this, message, "입력", JOptionPane.PLAIN_MESSAGE);
    }

    private JPanel createInputCard(String labelText, JTextField textField) {
        RoundedPanel p = new RoundedPanel(15, COLOR_CARD);
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                new EmptyBorder(10, 15, 10, 15)));
        p.setMaximumSize(new Dimension(400, 75));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(COLOR_PRIMARY);
        p.add(lbl, BorderLayout.NORTH);

        textField.setFont(FONT_SUBTITLE);
        textField.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        p.add(textField, BorderLayout.CENTER);

        return p;
    }

    private RoundedButton createSubmitButton(String text) {
        RoundedButton btn = new RoundedButton(text, 14);
        btn.setBackground(COLOR_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_SUBTITLE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(400, 50));
        btn.setPreferredSize(new Dimension(400, 50));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    // 원형 아이콘 + 라벨 형태의 퀵 액션 (시안 상단 아이콘 그룹 스타일)
    // 이모지는 환경에 따라 렌더링되지 않을 수 있어 벡터로 직접 그린 아이콘을 사용
    private JPanel createIconAction(String iconType, String text, ActionListener listener) {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setBackground(COLOR_BG);
        wrap.setCursor(new Cursor(Cursor.HAND_CURSOR));

        IconCircleButton circle = new IconCircleButton(iconType);
        circle.setBackground(COLOR_CARD);
        circle.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        circle.setPreferredSize(new Dimension(56, 56));
        circle.setMaximumSize(new Dimension(56, 56));
        circle.setAlignmentX(Component.CENTER_ALIGNMENT);
        circle.addActionListener(listener);

        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(COLOR_TEXT_DARK);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setBorder(new EmptyBorder(6, 0, 0, 0));

        wrap.add(circle);
        wrap.add(label);
        return wrap;
    }

    private static class NavButtonRefs {
        String cardName;
        JLabel icon;
        JLabel label;
    }

    private JPanel createBottomNavBar() {
        JPanel navBar = new JPanel(new GridLayout(1, 4));
        navBar.setBackground(COLOR_CARD);
        navBar.setPreferredSize(new Dimension(400, 60));
        navBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER));

        navBar.add(createNavButton("🏠", "홈", "HOME"));
        navBar.add(createNavButton("🔍", "계좌조회", "ACCOUNT"));
        navBar.add(createNavButton("⇄", "이체", "TRANSFER"));
        navBar.add(createNavButton("₩", "입출금", "DEPOSIT"));

        return navBar;
    }

    private JPanel createNavButton(String iconStr, String text, String cardName) {
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
        btnPanel.setBackground(COLOR_CARD);
        btnPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel icon = new JLabel(iconStr);
        icon.setFont(new Font("SansSerif", Font.PLAIN, 18));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(text);
        label.setFont(FONT_NAV);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnPanel.add(Box.createVerticalGlue());
        btnPanel.add(icon);
        btnPanel.add(label);
        btnPanel.add(Box.createVerticalGlue());

        NavButtonRefs refs = new NavButtonRefs();
        refs.cardName = cardName;
        refs.icon = icon;
        refs.label = label;
        navButtons.add(refs);

        btnPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showCard(cardName);
            }
        });
        return btnPanel;
    }

    // 하단 네비 활성 탭 강조 (시안처럼 선택된 탭만 파란색)
    private void updateNavHighlight() {
        for (NavButtonRefs refs : navButtons) {
            boolean active = refs.cardName.equals(currentCard);
            Color color = active ? COLOR_PRIMARY : COLOR_TEXT_GRAY;
            refs.icon.setForeground(color);
            refs.label.setForeground(color);
            refs.label.setFont(active ? FONT_NAV.deriveFont(Font.BOLD) : FONT_NAV.deriveFont(Font.PLAIN));
        }
    }

    // 콘솔 가로채기
    private void redirectSystemStreams() {
        OutputStream out = new OutputStream() {
            @Override
            public void write(int b) {}
            @Override
            public void write(byte[] b, int off, int len) {
                try {
                    String text = new String(b, off, len, "UTF-8");
                    SwingUtilities.invokeLater(() -> {
                        consoleArea.append(text);
                        consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
                    });
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            }
        };
        System.setOut(new PrintStream(out, true));
        System.setErr(new PrintStream(out, true));
    }

    // 둥근 테두리 패널
    class RoundedPanel extends JPanel {
        private int cornerRadius;
        private Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            super();
            this.cornerRadius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));
        }
    }

    // 둥근 버튼 (시안의 필/원형 버튼 스타일)
    class RoundedButton extends JButton {
        private int cornerRadius;

        public RoundedButton(String text, int radius) {
            super(text);
            this.cornerRadius = radius;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int radius = Math.min(cornerRadius, Math.min(getWidth(), getHeight()));
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 원형 배경 위에 벡터로 직접 그리는 아이콘 버튼 (이모지 미지원 환경 대응)
    class IconCircleButton extends JButton {
        private String iconType;

        public IconCircleButton(String iconType) {
            this.iconType = iconType;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 원형 배경
            g2.setColor(getBackground());
            g2.fillOval(0, 0, w, h);

            // 아이콘 (파란색 선/도형)
            g2.setColor(COLOR_PRIMARY);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int cx = w / 2;
            int cy = h / 2;

            switch (iconType) {
                case "user": {
                    // 머리 (원)
                    int headR = w / 7;
                    g2.fillOval(cx - headR, cy - headR - 6, headR * 2, headR * 2);
                    // 몸통 (아크)
                    int bodyW = (int) (w * 0.44);
                    int bodyH = (int) (h * 0.34);
                    g2.drawArc(cx - bodyW / 2, cy + 2, bodyW, bodyH, 0, 180);
                    break;
                }
                case "plus": {
                    int len = (int) (w * 0.26);
                    g2.drawLine(cx - len, cy, cx + len, cy);
                    g2.drawLine(cx, cy - len, cx, cy + len);
                    break;
                }
                case "list": {
                    int lineW = (int) (w * 0.4);
                    int startX = cx - lineW / 2;
                    int[] ys = { cy - 10, cy, cy + 10 };
                    for (int y : ys) {
                        g2.fillOval(startX - 8, y - 2, 4, 4);
                        g2.drawLine(startX, y, startX + lineW, y);
                    }
                    break;
                }
                case "trash": {
                    int bodyW = (int) (w * 0.32);
                    int bodyH = (int) (h * 0.32);
                    int bx = cx - bodyW / 2;
                    int by = cy - bodyH / 2 + 4;
                    // 뚜껑
                    g2.drawLine(bx - 4, by, bx + bodyW + 4, by);
                    g2.drawLine(cx - 5, by - 5, cx + 5, by - 5);
                    // 몸통
                    g2.drawLine(bx, by, bx + 2, by + bodyH);
                    g2.drawLine(bx + bodyW, by, bx + bodyW - 2, by + bodyH);
                    g2.drawLine(bx + 2, by + bodyH, bx + bodyW - 2, by + bodyH);
                    break;
                }
                default:
                    break;
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new EclipseBankApp().setVisible(true);
        });
    }
}