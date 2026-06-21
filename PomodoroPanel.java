import javax.swing.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 뽀모도로 타이머
 * 25분 집중 -> 5분 휴식 -> 4세트마다 15분 휴식
 * - 재생/일시정지/리셋 버튼
 * - 재생 시 sounds 폴더의 백색소음(WAV) 자동 재생, 음량 조절 슬라이더, 켜기/끄기 버튼
 */

public class PomodoroPanel extends JPanel {
 
    // 뽀모도로 타이머 (기본 25분, 휴식 5분, 4세트 돌면 15분 휴식)
    private enum Phase { FOCUS, SHORT_BREAK, LONG_BREAK }
 
    private static final int FOCUS_SEC       = 25 * 60;
    private static final int SHORT_BREAK_SEC = 5  * 60;
    private static final int LONG_BREAK_SEC  = 15 * 60;
    private static final int SETS_BEFORE_LONG_BREAK = 4;
 
    // 백색소음 음원파일 경로
    private static final String SOUND_FILE = "sounds/rain.wav";
 
    // png 아이콘 경로
    private static final String ICONS_DIR = "icons";
 
    private Phase phase = Phase.FOCUS;
    private int remainingSec = FOCUS_SEC;
    private int completedFocusSets = 0; // 15분 휴식 판단용 카운터
    private boolean running = false;
 
    private Timer swingTimer;          // 1초마다 화면 갱신
    private Clip soundClip;            // 백색소음 재생용
    private boolean soundOn = true;
    private float volume = 0.6f;     
 
    // UI 컴포넌트
    private JLabel phaseLabel;
    private JLabel timeLabel;
    private JButton playPauseBtn;
    private JButton resetBtn;
    private JButton soundToggleBtn;
    private JSlider volumeSlider;
    private JProgressBar progressBar;
 
    public PomodoroPanel() {
        buildUI();
    }
 
    // icons 폴더에서 아이콘 png 불러와서 리사이징
    private static ImageIcon loadIcon(String name, int size) {
        ImageIcon raw = new ImageIcon(ICONS_DIR + File.separator + name + ".png");
        Image scaled = raw.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
 
    // <UI 구성>-------------------------------------------------------
    private void buildUI() {
        removeAll();
        setLayout(new BorderLayout(0, 10));
        setBackground(ThemeManager.getSidebar());
        setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 14));
 
        // 몇분짜리 타이머인지
        phaseLabel = new JLabel(phaseText(), SwingConstants.CENTER);
        phaseLabel.setFont(ThemeManager.getBoldFont());
        phaseLabel.setForeground(phaseColor());
        add(phaseLabel, BorderLayout.NORTH);
 
        // 시간, 진행바 표시
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
 
        timeLabel = new JLabel(formatTime(remainingSec), SwingConstants.CENTER);
        timeLabel.setFont(new Font(ThemeManager.getFontName(), Font.BOLD, 40));
        timeLabel.setForeground(ThemeManager.getText());
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
 
        progressBar = new JProgressBar(0, totalSecForPhase());
        progressBar.setValue(totalSecForPhase() - remainingSec);
        progressBar.setStringPainted(false);
        progressBar.setForeground(phaseColor());
        progressBar.setBackground(ThemeManager.getBorder());
        progressBar.setMaximumSize(new Dimension(260, 8));
        progressBar.setPreferredSize(new Dimension(260, 8));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressBar.setBorder(null);
 
        center.add(Box.createVerticalGlue());
        center.add(timeLabel);
        center.add(Box.createVerticalStrut(10));
        center.add(progressBar);
        center.add(Box.createVerticalGlue());
        add(center, BorderLayout.CENTER);
 
        // 하단 컨트롤 버튼들
        add(buildControls(), BorderLayout.SOUTH);
 
        revalidate();
        repaint();
    }
 
    private JPanel buildControls() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
 
        // 재생/정지, 리셋 버튼
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        row1.setOpaque(false);
 
        playPauseBtn = circleIconButton(running ? "pause" : "play", ThemeManager.getAccent(), 48, 30);
        playPauseBtn.addActionListener(e -> toggleRunning());
 
        resetBtn = circleIconButton("reset", ThemeManager.getSubText(), 48, 30);
        resetBtn.addActionListener(e -> resetTimer());
 
        row1.add(playPauseBtn);
        row1.add(resetBtn);
 
        // 백색소음 음소거 버튼, 소리조절바
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
        row2.setOpaque(false);
 
        soundToggleBtn = flatIconButton(soundOn ? "speaker_on" : "speaker_off", 26);
        soundToggleBtn.setToolTipText("백색소음 켜기/끄기");
        soundToggleBtn.addActionListener(e -> toggleSound());
 
        volumeSlider = new JSlider(0, 100, (int) (volume * 100));
        volumeSlider.setOpaque(false);
        volumeSlider.setPreferredSize(new Dimension(110, 20));
        volumeSlider.setToolTipText("음량 조절");
        volumeSlider.addChangeListener(e -> {
            volume = volumeSlider.getValue() / 100f;
            applyVolume();
        });
 
        row2.add(soundToggleBtn);
        row2.add(volumeSlider);
 
        wrap.add(row1);
        wrap.add(row2);
        return wrap;
    }
 
    // 재생/정지, 리셋 버튼 원형아이콘
    private JButton circleIconButton(String iconName, Color bgColor, int btnSize, int iconSize) {
        JButton b = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        b.setPreferredSize(new Dimension(btnSize, btnSize));
        b.setBackground(bgColor);
        b.setIcon(loadIcon(iconName, iconSize));
        b.setHorizontalAlignment(SwingConstants.CENTER);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
 
    // 스피커 버튼용
    private JButton flatIconButton(String iconName, int iconSize) {
        JButton b = new JButton(loadIcon(iconName, iconSize));
        b.setPreferredSize(new Dimension(iconSize + 14, iconSize + 10));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
 
    // <뽀모도로 타이머> -----------------------------------------------------------
    private void toggleRunning() {
        running = !running;
        playPauseBtn.setIcon(loadIcon(running ? "pause" : "play", 30));
 
        if (running) {
            startSwingTimer();
            if (soundOn) playSound();
        } else {
            stopSwingTimer();
            pauseSound();
        }
    }
 
    private void startSwingTimer() {
        if (swingTimer != null && swingTimer.isRunning()) return;
        swingTimer = new Timer(1000, e -> tick());
        swingTimer.start();
    }
 
    private void stopSwingTimer() {
        if (swingTimer != null) swingTimer.stop();
    }
 
    private void tick() {
        remainingSec--;
        if (remainingSec <= 0) {
            advancePhase();
        }
        updateDisplay();
    }
 
    // 타이머 한 단계 끝나면 다음 단계로 자동전환하기 (25분 집중 - 5분 휴식 반복하다가 4세트에 15분 휴식으로)
    private void advancePhase() {
        if (phase == Phase.FOCUS) {
            completedFocusSets++;
            if (completedFocusSets % SETS_BEFORE_LONG_BREAK == 0) {
                phase = Phase.LONG_BREAK;
                remainingSec = LONG_BREAK_SEC;
            } else {
                phase = Phase.SHORT_BREAK;
                remainingSec = SHORT_BREAK_SEC;
            }
        } else {
            // 휴식 끝나면 다시 집중단계로 돌아가기
            phase = Phase.FOCUS;
            remainingSec = FOCUS_SEC;
        }
        phaseLabel.setText(phaseText());
        phaseLabel.setForeground(phaseColor());
        progressBar.setMaximum(totalSecForPhase());
        progressBar.setForeground(phaseColor());
 
        // 단계 전환 알림음
        Toolkit.getDefaultToolkit().beep();
    }
 
    private void resetTimer() {
        running = false;
        stopSwingTimer();
        stopSound();
        phase = Phase.FOCUS;
        remainingSec = FOCUS_SEC;
        completedFocusSets = 0;
        playPauseBtn.setIcon(loadIcon("play", 30));
        phaseLabel.setText(phaseText());
        phaseLabel.setForeground(phaseColor());
        progressBar.setMaximum(totalSecForPhase());
        progressBar.setForeground(phaseColor());
        updateDisplay();
    }
 
    private void updateDisplay() {
        timeLabel.setText(formatTime(remainingSec));
        progressBar.setValue(totalSecForPhase() - remainingSec);
    }
 
    private int totalSecForPhase() {
        return switch (phase) {
            case FOCUS -> FOCUS_SEC;
            case SHORT_BREAK -> SHORT_BREAK_SEC;
            case LONG_BREAK -> LONG_BREAK_SEC;
        };
    }
 
    private String phaseText() {
        return switch (phase) {
            case FOCUS -> "집중 시간 25분";
            case SHORT_BREAK -> "짧은 휴식 5분";
            case LONG_BREAK -> "긴 휴식 15분";
        };
    }
 
    private Color phaseColor() {
        return switch (phase) {
            case FOCUS -> ThemeManager.getQ1Header();
            case SHORT_BREAK -> ThemeManager.getQ3Header();
            case LONG_BREAK -> ThemeManager.getQ4Header();
        };
    }
 
    private String formatTime(int totalSec) {
        int m = totalSec / 60;
        int s = totalSec % 60;
        return String.format("%02d:%02d", m, s);
    }
 
    // 백색소음 재생
    private void playSound() {
        try {
            if (soundClip == null) {
                File file = new File(SOUND_FILE);
                if (!file.exists()) {
                    System.err.println("백색소음 파일을 찾을 수 없음: " + file.getAbsolutePath());
                    return;
                }
                AudioInputStream ais = AudioSystem.getAudioInputStream(file);
                soundClip = AudioSystem.getClip();
                soundClip.open(ais);
                soundClip.loop(Clip.LOOP_CONTINUOUSLY); // 무한 반복 재생
                applyVolume();
            } else {
                soundClip.loop(Clip.LOOP_CONTINUOUSLY);
            }
            soundClip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("백색소음 재생 실패: " + e.getMessage());
        }
    }
 
    private void pauseSound() {
        if (soundClip != null && soundClip.isRunning()) {
            soundClip.stop();
        }
    }
 
    private void stopSound() {
        if (soundClip != null) {
            soundClip.stop();
            soundClip.setFramePosition(0);
        }
    }
 
    private void toggleSound() {
        soundOn = !soundOn;
        soundToggleBtn.setIcon(loadIcon(soundOn ? "speaker_on" : "speaker_off", 26));
        if (running) {
            if (soundOn) playSound(); else pauseSound();
        }
    }
 
    private void applyVolume() {
        if (soundClip == null) return;
        try {
            FloatControl gainControl = (FloatControl) soundClip.getControl(FloatControl.Type.MASTER_GAIN);
            float min = gainControl.getMinimum();
            float max = gainControl.getMaximum();
            float gain;
            if (volume <= 0f) {
                gain = min;
            } else {
                gain = (float) (Math.log10(volume) * 20.0);
                gain = Math.max(min, Math.min(max, gain));
            }
            gainControl.setValue(gain);
        } catch (IllegalArgumentException ex) {
        }
    }
 
    // 테마 변경 시 외부에서 호출
    public void refresh() {
        buildUI();
    }
}