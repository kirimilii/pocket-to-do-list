import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class SplashScreen extends JFrame {

    public SplashScreen() {
        setTitle("Pocket To-Do");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(false);
        setResizable(false);

        // 스윙창 아이콘
        ImageIcon icon = new ImageIcon("icon.png");
        setIconImage(icon.getImage());

        buildUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // 배경 그라디언트
                Graphics2D g2 = (Graphics2D) g;
                Color c1 = ThemeManager.getBg();
                Color c2 = ThemeManager.getSidebar();
                GradientPaint gp = new GradientPaint(0, 0, c1, 0, getHeight(), c2);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setPreferredSize(new Dimension(520, 460));
        root.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        setContentPane(root);

        // <설정 버튼 (왼쪽 위)>-------------------------------------------------------------
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topBar.setOpaque(false);
        JButton settingsBtn = new JButton("설정");
        settingsBtn.setFont(ThemeManager.getFont());
        settingsBtn.setForeground(ThemeManager.getSubText());
        settingsBtn.setBackground(new Color(0, 0, 0, 0));
        settingsBtn.setBorderPainted(false);
        settingsBtn.setContentAreaFilled(false);
        settingsBtn.setFocusPainted(false);
        settingsBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        settingsBtn.addActionListener(e ->
            new SettingsDialog(this, () -> {
                getContentPane().removeAll();
                buildUI();
                revalidate();
                repaint();
            }).setVisible(true)
        );
        topBar.add(settingsBtn);
        root.add(topBar, BorderLayout.NORTH);

        // <중앙 로고 + 문구> ------------------------------------------------
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // 로고 이미지
        JLabel logoLabel = loadLogo();
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(logoLabel);
        center.add(Box.createVerticalStrut(10));

        // 앱 이름
        JLabel appName = new JLabel("My Pocket To-Do");
        appName.setFont(new Font(ThemeManager.getFontName(), Font.BOLD, 32));
        appName.setForeground(ThemeManager.getAccent());
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(appName);

        // 부제목
        JLabel sub = new JLabel("아이젠하워 매트릭스로 효율적인 일정 관리하기");
        sub.setFont(ThemeManager.getSmallFont());
        sub.setForeground(ThemeManager.getSubText());
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(Box.createVerticalStrut(8));
        center.add(sub);

        root.add(center, BorderLayout.CENTER);

        // <투두리스트로 들어가는 버튼>---------------------------------------------------------------
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);

        JButton enterBtn = new JButton("  ▶  시작하기  ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) { /* 기본 테두리 숨김 */ }
        };
        enterBtn.setFont(new Font(ThemeManager.getFontName(), Font.BOLD, 16));
        enterBtn.setForeground(ThemeManager.getButtonText());
        enterBtn.setBackground(ThemeManager.getButton());
        enterBtn.setFocusPainted(false);
        enterBtn.setBorderPainted(false);
        enterBtn.setContentAreaFilled(false);
        enterBtn.setOpaque(false);
        enterBtn.setPreferredSize(new Dimension(200, 50));
        enterBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // 마우스오버
        enterBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                enterBtn.setBackground(ThemeManager.getButton().darker());
            }
            @Override public void mouseExited(MouseEvent e) {
                enterBtn.setBackground(ThemeManager.getButton());
            }
        });

        enterBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> {
                MainApp app = new MainApp();
                app.setVisible(true);
            });
        });

        bottom.add(enterBtn);
        root.add(bottom, BorderLayout.SOUTH);
    }

    private JLabel loadLogo() {
        // 로고 파일 경로 찾기
        String[] paths = { "logo.png", "../logo.png", "src/logo.png" };
        for (String path : paths) {
            File f = new File(path);
            if (f.exists()) {
                try {
                    ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                    Image scaled = icon.getImage().getScaledInstance(400, 150, Image.SCALE_SMOOTH);
                    return new JLabel(new ImageIcon(scaled));
                } catch (Exception ignored) {}
            }
        }
        // 로고 없을 때 대체 텍스트
        JLabel placeholder = new JLabel("POCKET TO-DO", SwingConstants.CENTER);
        placeholder.setFont(new Font(ThemeManager.getFontName(), Font.PLAIN, 80));
        placeholder.setPreferredSize(new Dimension(160, 160));
        return placeholder;
    }
}
