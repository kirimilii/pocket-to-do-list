import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SettingsDialog extends JDialog {

    private final Runnable onApply;

    public SettingsDialog(JFrame parent, Runnable onApply) {
        super(parent, "설정", true);
        this.onApply = onApply;
        buildUI();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void buildUI() {
        Color bg     = ThemeManager.getBg();
        Color text   = ThemeManager.getText();
        Color border = ThemeManager.getBorder();
        Color accent = ThemeManager.getAccent();

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(bg);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        setContentPane(root);

        // 제목
        JLabel title = new JLabel("설정");
        title.setFont(ThemeManager.getTitleFont());
        title.setForeground(accent);
        root.add(title, BorderLayout.NORTH);

        // 옵션 패널
        JPanel opts = new JPanel(new GridBagLayout());
        opts.setBackground(bg);
        opts.setBorder(BorderFactory.createEmptyBorder(18, 0, 18, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 16);
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = ThemeManager.getBoldFont();

        // <색상 테마>---------------------------------------------------------
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel themeLabel = new JLabel("색상 테마");
        themeLabel.setFont(labelFont);
        themeLabel.setForeground(text);
        opts.add(themeLabel, gbc);

        String[] themes = {"라이트 테마", "다크 테마", "파스텔 테마"};
        JComboBox<String> themeBox = new JComboBox<>(themes);
        themeBox.setFont(ThemeManager.getFont());
        themeBox.setBackground(ThemeManager.getPanel());
        themeBox.setForeground(text);
        themeBox.setSelectedIndex(switch (ThemeManager.getTheme()) {
            case DARK -> 1; case PASTEL -> 2; default -> 0;
        });
        styleCombo(themeBox);
        gbc.gridx = 1;
        opts.add(themeBox, gbc);

        // <폰트>-------------------------------------------------------------
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel fontLabel = new JLabel("폰트");
        fontLabel.setFont(labelFont);
        fontLabel.setForeground(text);
        opts.add(fontLabel, gbc);

       
        java.util.List<String> fontList = new java.util.ArrayList<>();
        // 커스텀 폰트 목록
        fontList.addAll(ThemeManager.getCustomFontNames());
         // 기본 폰트 목록
        fontList.add("나눔고딕");
        fontList.add("맑은 고딕");
        


        String[] fonts = fontList.toArray(new String[0]);
        JComboBox<String> fontBox = new JComboBox<>(fonts);
        fontBox.setBackground(ThemeManager.getPanel());
        fontBox.setForeground(text);
        // 폰트 미리보기
        fontBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String fontName = (String) value;
                lbl.setFont(new Font(fontName, Font.PLAIN, ThemeManager.getFontSize()));
                lbl.setText(fontName);
                return lbl;
            }
        });
        String cur = ThemeManager.getFontName();
        for (int i = 0; i < fonts.length; i++) {
            if (fonts[i].equals(cur)) { fontBox.setSelectedIndex(i); break; }
        }
        styleCombo(fontBox);
        gbc.gridx = 1;
        opts.add(fontBox, gbc);

        // <글자 크기>--------------------------------------------------------
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel sizeLabel = new JLabel("글자 크기");
        sizeLabel.setFont(labelFont);
        sizeLabel.setForeground(text);
        opts.add(sizeLabel, gbc);

        String[] sizes = {"13", "14", "15", "16", "18", "20", "24"};
        JComboBox<String> sizeBox = new JComboBox<>(sizes);
        sizeBox.setFont(ThemeManager.getFont());
        sizeBox.setBackground(ThemeManager.getPanel());
        sizeBox.setForeground(text);
        String curSize = String.valueOf(ThemeManager.getFontSize());
        for (int i = 0; i < sizes.length; i++) {
            if (sizes[i].equals(curSize)) { sizeBox.setSelectedIndex(i); break; }
        }
        styleCombo(sizeBox);
        gbc.gridx = 1;
        opts.add(sizeBox, gbc);

        root.add(opts, BorderLayout.CENTER);

        // <버튼> -----------------------------------------------
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(bg);

        JButton cancelBtn = makeBtn("취소", ThemeManager.getBorder(), text);
        JButton applyBtn  = makeBtn("적용", accent, ThemeManager.getButtonText());

        cancelBtn.addActionListener(e -> dispose());
        applyBtn.addActionListener(e -> {
            // 테마
            ThemeManager.setTheme(switch (themeBox.getSelectedIndex()) {
                case 1  -> ThemeManager.Theme.DARK;
                case 2  -> ThemeManager.Theme.PASTEL;
                default -> ThemeManager.Theme.LIGHT;
            });
            // 폰트
            ThemeManager.setFontName((String) fontBox.getSelectedItem());
            // 크기
            ThemeManager.setFontSize(Integer.parseInt((String) sizeBox.getSelectedItem()));

            dispose();
            if (onApply != null) onApply.run();
        });

        btnPanel.add(cancelBtn);
        btnPanel.add(applyBtn);
        root.add(btnPanel, BorderLayout.SOUTH);
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setPreferredSize(new Dimension(180, 32));
        cb.setBorder(BorderFactory.createLineBorder(ThemeManager.getBorder()));
    }

    private JButton makeBtn(String label, Color bg, Color fg) {
        JButton b = new JButton(label);
        b.setFont(ThemeManager.getBoldFont());
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(80, 34));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
