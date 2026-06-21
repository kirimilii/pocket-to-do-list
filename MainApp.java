import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class MainApp extends JFrame {

    private CalendarPanel calendarPanel;
    private EisenhowerPanel eisenhowerPanel;
    private PomodoroPanel pomodoroPanel;


    public MainApp() {
        setTitle("Pocket To-Do");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setPreferredSize(new Dimension(1280, 760));
        
        // 스윙창 아이콘
        ImageIcon icon = new ImageIcon("icon.png");
        setIconImage(icon.getImage());

        buildUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        getContentPane().removeAll();
        getContentPane().setBackground(ThemeManager.getBg());
        setLayout(new BorderLayout());

        // 상단 툴바
        JPanel toolbar = buildToolbar();
        add(toolbar, BorderLayout.NORTH);

        // 좌측 캘린더 + 뽀모도로타이머
        calendarPanel = new CalendarPanel(date -> {
            eisenhowerPanel.setDate(date);
        });

        pomodoroPanel = new PomodoroPanel();

        JSplitPane leftSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, calendarPanel, pomodoroPanel);
        leftSplit.setResizeWeight(0.5);
        leftSplit.setDividerSize(1);
        leftSplit.setContinuousLayout(true);
        leftSplit.setBorder(null);
        leftSplit.setBackground(ThemeManager.getSidebar());

        // 좌측 전체 레퍼
        JPanel calWrapper = new JPanel(new BorderLayout());
        calWrapper.setBackground(ThemeManager.getSidebar());
        calWrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.getBorder()));
        calWrapper.add(leftSplit, BorderLayout.CENTER);
        calWrapper.setPreferredSize(new Dimension(280, 0));

        // 우측 아이젠하워 매트릭스
        eisenhowerPanel = new EisenhowerPanel(LocalDate.now());

        // 화면분할
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, calWrapper, eisenhowerPanel);
        split.setDividerLocation(280);
        split.setDividerSize(1);
        split.setContinuousLayout(true);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(ThemeManager.getSidebar());
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeManager.getBorder()),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        // 설정 버튼 (좌측 상단)
        JButton settingsBtn = new JButton("설정");
        settingsBtn.setFont(ThemeManager.getFont());
        settingsBtn.setForeground(ThemeManager.getSubText());
        settingsBtn.setBackground(ThemeManager.getSidebar());
        settingsBtn.setBorderPainted(false);
        settingsBtn.setFocusPainted(false);
        settingsBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        settingsBtn.addActionListener(e -> openSettings());

        // 제목 (중앙)
        JLabel title = new JLabel("Pocket TO-DO list", SwingConstants.CENTER);
        title.setFont(ThemeManager.getTitleFont());
        title.setForeground(ThemeManager.getAccent());

        bar.add(settingsBtn, BorderLayout.WEST);
        bar.add(title,       BorderLayout.CENTER);
        return bar;
    }

    private void openSettings() {
        new SettingsDialog(this, () -> {
            // 테마 적용 후 전체 UI 재빌드
            buildUI();
        }).setVisible(true);
    }
}
