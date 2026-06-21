import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;
import java.util.function.Consumer;

public class CalendarPanel extends JPanel {

    private YearMonth currentMonth;
    private LocalDate selectedDate;
    private final Consumer<LocalDate> onDateSelected;

    // 내부 UI
    private JLabel monthLabel;
    private JPanel gridPanel;

    public CalendarPanel(Consumer<LocalDate> onDateSelected) {
        this.onDateSelected = onDateSelected;
        this.currentMonth = YearMonth.now();
        this.selectedDate = LocalDate.now();
        setLayout(new BorderLayout(0, 8));
        buildUI();
    }

    // <전체 UI 구성> ------------------------------------------------
    private void buildUI() {
        removeAll();
        setBackground(ThemeManager.getSidebar());
        setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildGrid(),    BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    // 월 이동
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(ThemeManager.getSidebar());

        JButton prev = arrowBtn("‹");
        JButton next = arrowBtn("›");

        monthLabel = new JLabel("", SwingConstants.CENTER);
        updateMonthLabel();

        prev.addActionListener(e -> { currentMonth = currentMonth.minusMonths(1); refresh(); });
        next.addActionListener(e -> { currentMonth = currentMonth.plusMonths(1);  refresh(); });

        p.add(prev,       BorderLayout.WEST);
        p.add(monthLabel, BorderLayout.CENTER);
        p.add(next,       BorderLayout.EAST);
        return p;
    }

    // 캘린더 그리드
    private JPanel buildGrid() {
        gridPanel = new JPanel(new GridLayout(0, 7, 3, 3));
        gridPanel.setBackground(ThemeManager.getSidebar());

        // 요일 헤더
        String[] days = {"일", "월", "화", "수", "목", "금", "토"};
        for (int i = 0; i < 7; i++) {
            JLabel lbl = new JLabel(days[i], SwingConstants.CENTER);
            lbl.setFont(ThemeManager.getSmallFont().deriveFont(Font.BOLD));
            lbl.setForeground(i == 0 ? new Color(0xE74C3C)
                            : i == 6 ? ThemeManager.getAccent()
                            : ThemeManager.getSubText());
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 6, 0));
            gridPanel.add(lbl);
        }

        // 날짜 채우기
        LocalDate first = currentMonth.atDay(1);
        int startDow = first.getDayOfWeek().getValue() % 7; // 0=일 ~ 6=토

        for (int i = 0; i < startDow; i++) gridPanel.add(new JLabel(""));

        int daysInMonth = currentMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();

        for (int d = 1; d <= daysInMonth; d++) {
            LocalDate date = currentMonth.atDay(d);
            gridPanel.add(makeDayCell(date, today));
        }
        return gridPanel;
    }

    // 날짜 셀
    private JLabel makeDayCell(LocalDate date, LocalDate today) {
        boolean isSelected = date.equals(selectedDate);
        boolean isToday    = date.equals(today);
        boolean hasTask    = DataManager.hasAnyTask(fmt(date));
        int dow = date.getDayOfWeek().getValue() % 7;

        JLabel lbl = new JLabel(String.valueOf(date.getDayOfMonth()), SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected) {
                    g2.setColor(ThemeManager.getAccent());
                    g2.fillOval(2, 2, getWidth()-4, getHeight()-4);
                } else if (isToday) {
                    g2.setColor(ThemeManager.getAccent().darker());
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawOval(2, 2, getWidth()-5, getHeight()-5);
                }
                g2.dispose();
                super.paintComponent(g);
                // 할 일이 등록되면 하단에 . 나오게 하기
                if (hasTask && !isSelected) {
                    Graphics2D g3 = (Graphics2D) g.create();
                    g3.setColor(ThemeManager.getAccent());
                    g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int cx = getWidth() / 2;
                    g3.fillOval(cx - 2, getHeight() - 5, 4, 4);
                    g3.dispose();
                }
            }
        };

        lbl.setFont(ThemeManager.getSmallFont());
        lbl.setOpaque(false);
        lbl.setPreferredSize(new Dimension(32, 32));
        lbl.setForeground(
            isSelected ? Color.WHITE
          : dow == 0   ? new Color(0xE74C3C)
          : dow == 6   ? ThemeManager.getAccent()
          :              ThemeManager.getText()
        );
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lbl.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                selectedDate = date;
                refresh();
                if (onDateSelected != null) onDateSelected.accept(date);
            }
        });
        return lbl;
    }

    // 오늘 날짜
    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        p.setBackground(ThemeManager.getSidebar());
        JButton todayBtn = new JButton("오늘");
        todayBtn.setFont(ThemeManager.getSmallFont());
        todayBtn.setForeground(ThemeManager.getAccent());
        todayBtn.setBackground(ThemeManager.getSidebar());
        todayBtn.setBorderPainted(false);
        todayBtn.setFocusPainted(false);
        todayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        todayBtn.addActionListener(e -> {
            currentMonth = YearMonth.now();
            selectedDate = LocalDate.now();
            refresh();
            if (onDateSelected != null) onDateSelected.accept(selectedDate);
        });
        p.add(todayBtn);
        return p;
    }

    // 유틸
    private void updateMonthLabel() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy년 MM월");
        monthLabel.setText(currentMonth.format(fmt));
        monthLabel.setFont(ThemeManager.getBoldFont());
        monthLabel.setForeground(ThemeManager.getText());
    }

    public void refresh() {
        buildUI();
    }

    private JButton arrowBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font(ThemeManager.getFontName(), Font.BOLD, 16));
        b.setForeground(ThemeManager.getSubText());
        b.setBackground(ThemeManager.getSidebar());
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private String fmt(LocalDate d) {
        return d.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public LocalDate getSelectedDate() { return selectedDate; }
}
