import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EisenhowerPanel extends JPanel {

    private LocalDate currentDate;
    private JLabel dateLabel;
    // 4개 사분면 패널
    private QuadrantPanel q1, q2, q3, q4;

    public EisenhowerPanel(LocalDate date) {
        this.currentDate = date;
        setLayout(new BorderLayout(0, 12));
        setBackground(ThemeManager.getBg());
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        buildUI();
    }

    private void buildUI() {
        removeAll();

        // <상단 날짜 레이블> ------------------------------------------------------------
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setBackground(ThemeManager.getBg());
        dateLabel = new JLabel(formatDate(currentDate));
        dateLabel.setFont(ThemeManager.getTitleFont());
        dateLabel.setForeground(ThemeManager.getText());
        top.add(dateLabel);
        add(top, BorderLayout.NORTH);

        // <아이젠하워 4사분면 그리드> -----------------------------------------------------
        JPanel matrix = new JPanel(new GridLayout(2, 2, 10, 10));
        matrix.setBackground(ThemeManager.getBg());

        q1 = new QuadrantPanel("Q1", "<중요하고 급한 일>",      "지금 당장 처리하세요",      ThemeManager.getQ1Bg(), ThemeManager.getQ1Header());
        q2 = new QuadrantPanel("Q2", "<중요하지 않지만 급한 일>", "빠르게 처리하거나 삭제하세요",ThemeManager.getQ2Bg(), ThemeManager.getQ2Header());
        q3 = new QuadrantPanel("Q3", "<중요하지만 급하지는 않은 일>","계획을 세워 처리하세요",ThemeManager.getQ3Bg(), ThemeManager.getQ3Header());
        q4 = new QuadrantPanel("Q4", "<중요하지도 급하지도 않은 일>","나중에 하거나 삭제하세요",  ThemeManager.getQ4Bg(), ThemeManager.getQ4Header());

        matrix.add(q1);
        matrix.add(q2);
        matrix.add(q3);
        matrix.add(q4);

        add(matrix, BorderLayout.CENTER);
        loadAllQuadrants();
        revalidate();
        repaint();
    }

    // <날짜 변경>
    public void setDate(LocalDate date) {
        this.currentDate = date;
        buildUI();
    }

    // <전체 테마 갱신>
    public void refresh() {
        buildUI();
    }

    // <데이터 로드>
    private void loadAllQuadrants() {
        String d = fmtDate(currentDate);
        q1.loadTasks(d);
        q2.loadTasks(d);
        q3.loadTasks(d);
        q4.loadTasks(d);
    }

    private String fmtDate(LocalDate d) {
        return d.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    private String formatDate(LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 (E)"));
    }

    // <사분면 패널> ------------------------------------------------
    private class QuadrantPanel extends JPanel {

        private final String quad;
        private final String title;
        private final DefaultListModel<TaskItem> model;
        private JList<TaskItem> list;
        private JTextField input;
        private Color bgColor;
        private Color headerColor;

        public QuadrantPanel(String quad, String title, String hint, Color bg, Color header) {
            this.quad        = quad;
            this.title       = title;
            this.bgColor     = bg;
            this.headerColor = header;
            this.model       = new DefaultListModel<>();
            buildQuadUI(hint);
        }

        private void buildQuadUI(String hint) {
            setLayout(new BorderLayout(0, 6));
            setBackground(bgColor);
            setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(headerColor.darker(), 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));

            // <헤더> ------------------------------------------
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(bgColor);

            JLabel titleLbl = new JLabel(title);
            titleLbl.setFont(ThemeManager.getBoldFont());
            titleLbl.setForeground(headerColor);

            JLabel hintLbl = new JLabel(hint);
            hintLbl.setFont(ThemeManager.getSmallFont());
            hintLbl.setForeground(ThemeManager.getSubText());

            header.add(titleLbl, BorderLayout.NORTH);
            header.add(hintLbl,  BorderLayout.SOUTH);
            add(header, BorderLayout.NORTH);

            // <리스트> -----------------------------------------
            list = new JList<>(model);
            list.setFont(ThemeManager.getFont());
            list.setBackground(bgColor);
            list.setForeground(ThemeManager.getText());
            list.setSelectionBackground(headerColor.brighter());
            list.setSelectionForeground(Color.WHITE);
            list.setCellRenderer(new TaskCellRenderer());
            list.setFixedCellHeight(30);
            list.setBorder(null);

            // <체크박스 영역 클릭 감지 → 완료 토글>
            list.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int idx = list.locationToIndex(e.getPoint());
                    if (idx < 0) return;
                    Rectangle cellBounds = list.getCellBounds(idx, idx);
                    if (cellBounds == null) return;

                    // 클릭 좌표를 셀 내부 좌표로 변환하기
                    int xInCell = e.getX() - cellBounds.x;

                    // 체크박스 위치
                    boolean clickedCheckbox = xInCell >= 4 && xInCell <= 22;

                    if (clickedCheckbox) {
                        toggleDone(idx);
                    } else if (e.getClickCount() == 2) {
                        editTask(idx);
                    } else {
                        list.setSelectedIndex(idx);
                    }
                }
            });

            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(null);
            scroll.setBackground(bgColor);
            scroll.getViewport().setBackground(bgColor);
            scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
            add(scroll, BorderLayout.CENTER);

            // <입력창+버튼> --------------------------------------
            JPanel bottom = new JPanel(new BorderLayout(6, 0));
            bottom.setBackground(bgColor);
            bottom.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

            input = new JTextField();
            input.setFont(ThemeManager.getFont());
            input.setBackground(ThemeManager.getPanel());
            input.setForeground(ThemeManager.getText());
            input.setCaretColor(ThemeManager.getText());
            input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder()),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
            ));

            JPanel btnRow = new JPanel(new GridLayout(1, 2, 4, 0));
            btnRow.setBackground(bgColor);

            JButton addBtn = smallBtn("+ 추가", headerColor);
            JButton delBtn = smallBtn("- 삭제", ThemeManager.getSubText());

            addBtn.addActionListener(e -> addTask());
            delBtn.addActionListener(e -> deleteTask());
            input.addActionListener(e -> addTask());

            btnRow.add(addBtn);
            btnRow.add(delBtn);
            bottom.add(input,  BorderLayout.CENTER);
            bottom.add(btnRow, BorderLayout.EAST);
            add(bottom, BorderLayout.SOUTH);
        }

        public void loadTasks(String date) {
            model.clear();
            List<TaskItem> tasks = DataManager.getTasks(date, quad);
            for (TaskItem t : tasks) model.addElement(t);
        }

        private void addTask() {
            String txt = input.getText().trim();
            if (txt.isEmpty()) return;
            DataManager.addTask(fmtDate(currentDate), quad, txt);
            model.addElement(new TaskItem(txt, false));
            input.setText("");
        }

        private void deleteTask() {
            int idx = list.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(this, "삭제할 항목을 선택하세요.", "알림", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            DataManager.removeTask(fmtDate(currentDate), quad, idx);
            model.remove(idx);
        }

        private void editTask(int idx) {
            if (idx < 0) return;
            TaskItem current = model.get(idx);
            String newVal = JOptionPane.showInputDialog(this, "할 일 수정:", current.getText());
            if (newVal != null && !newVal.isBlank()) {
                DataManager.updateTask(fmtDate(currentDate), quad, idx, newVal.trim());
                current.setText(newVal.trim());
                list.repaint();
            }
        }

        // 체크박스 누르면 완료 상태 반전 + 취소선 갱신 + 저장
        private void toggleDone(int idx) {
            TaskItem item = model.get(idx);
            boolean newDone = !item.isDone();
            item.setDone(newDone);
            DataManager.setTaskDone(fmtDate(currentDate), quad, idx, newDone);
            list.repaint();
        }

        private JButton smallBtn(String label, Color bg) {
            JButton b = new JButton(label);
            b.setFont(ThemeManager.getSmallFont());
            b.setBackground(bg);
            b.setForeground(Color.WHITE);
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            b.setOpaque(true);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return b;
        }

        // 체크박스, 취소선 그리기
        private class TaskCellRenderer extends JPanel implements ListCellRenderer<TaskItem> {

            private TaskItem currentItem;
            private boolean currentSelected;

            TaskCellRenderer() {
                setOpaque(true);
            }

            @Override
            public Component getListCellRendererComponent(JList<? extends TaskItem> list, TaskItem value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                this.currentItem = value;
                this.currentSelected = isSelected;
                setBackground(isSelected ? list.getSelectionBackground() : bgColor);
                setPreferredSize(new Dimension(100, 28));
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                if (currentItem == null) { g2.dispose(); return; }

                int h = getHeight();
                int checkboxY = (h - 16) / 2;

                // <체크박스 그리기>
                g2.setColor(currentItem.isDone() ? headerColor : ThemeManager.getSubText());
                g2.setStroke(new BasicStroke(1.6f));
                RoundRectangle2D box = new RoundRectangle2D.Float(4, checkboxY, 16, 16, 4, 4);
                if (currentItem.isDone()) {
                    g2.fill(box);
                    // 체크 표시
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(7, checkboxY + 8, 10, checkboxY + 12);
                    g2.drawLine(10, checkboxY + 12, 16, checkboxY + 4);
                } else {
                    g2.draw(box);
                }

                // <텍스트 + 취소선>
                Color textColor = currentSelected
                        ? Color.WHITE
                        : currentItem.isDone() ? ThemeManager.getSubText() : ThemeManager.getText();
                g2.setColor(textColor);
                g2.setFont(ThemeManager.getFont());
                FontMetrics fm = g2.getFontMetrics();
                int textX = 28;
                int textY = h / 2 + fm.getAscent() / 2 - 2;
                String text = currentItem.getText();
                g2.drawString(text, textX, textY);

                // 완료된 항목이면 취소선 그리기
                if (currentItem.isDone()) {
                    int textWidth = fm.stringWidth(text);
                    int lineY = h / 2;
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.drawLine(textX, lineY, textX + textWidth, lineY);
                }

                g2.dispose();
            }
        }
    }
}
