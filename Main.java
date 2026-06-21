import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 룩앤필 설정
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // EDT(이벤트 디스패치 스레드)에서 UI 실행
        SwingUtilities.invokeLater(() -> {
            SplashScreen splash = new SplashScreen();
            splash.setVisible(true);
        });
    }
}
