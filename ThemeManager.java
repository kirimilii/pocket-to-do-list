import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ThemeManager {

    public enum Theme { LIGHT, DARK, PASTEL }

    private static Theme currentTheme = Theme.LIGHT;
    private static String currentFont = "Pretendard Medium";
    private static int currentFontSize = 18;

    // <커스텀 폰트 관리>-------------------------------------
    private static final Map<String, String> FONT_FILE_TO_FAMILY = new LinkedHashMap<>();
    static {
        FONT_FILE_TO_FAMILY.put("Pretendard-Medium.ttf", "Pretendard Medium");
        FONT_FILE_TO_FAMILY.put("Hakgyoansim_NalgaeR.ttf", "Hakgyoansim Nalgae R");
        FONT_FILE_TO_FAMILY.put("GalmuriMono9.ttf", "GalmuriMono9 Regular");
        FONT_FILE_TO_FAMILY.put("Freesentation-4Regular.ttf", "Freesentation4");
    }

    private static final String FONTS_DIR = "fonts";
    private static final List<String> customFontNames = new ArrayList<>();

    static {
        loadCustomFonts();
    }

    private static void loadCustomFonts() {
        File dir = new File(FONTS_DIR);
        if (!dir.exists() || !dir.isDirectory()) {
            System.err.println("fonts 폴더를 찾을 수 없음: " + dir.getAbsolutePath());
            return;
        }

        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();

        for (Map.Entry<String, String> entry : FONT_FILE_TO_FAMILY.entrySet()) {
            String fileName   = entry.getKey();
            String familyName = entry.getValue();
            File f = new File(dir, fileName);

            if (!f.exists()) {
                System.err.println("폰트 파일 없음: " + f.getPath());
                continue;
            }
            try {
                Font font = Font.createFont(Font.TRUETYPE_FONT, f);
                ge.registerFont(font);
                customFontNames.add(familyName);
            } catch (Exception e) {
                System.err.println("폰트 로드 실패: " + fileName + " (" + e.getMessage() + ")");
            }
        }
    }

    // 설정 창 드롭다운에서 쓸 커스텀 폰트 이름 목록
    public static List<String> getCustomFontNames() {
        return customFontNames;
    }

    

    // <테마별 색상 정의>---------------------------------------------------
    // 라이트테마
    private static final Color L_BG        = new Color(0xF9F9F9);
    private static final Color L_SIDEBAR   = new Color(0xFFFFFF);
    private static final Color L_PANEL     = new Color(0xFFFFFF);
    private static final Color L_ACCENT    = new Color(0x4A90D9);
    private static final Color L_TEXT      = new Color(0x1A1A2E);
    private static final Color L_SUB      = new Color(0x6B7280);
    private static final Color L_BORDER    = new Color(0xE5E7EB);
    private static final Color L_Q1       = new Color(0xFFF1F1); // 급+중요
    private static final Color L_Q2       = new Color(0xFFF8EC); // 급+안중요
    private static final Color L_Q3       = new Color(0xF0F7FF); // 안급+중요
    private static final Color L_Q4       = new Color(0xF5F5F5); // 안급+안중요
    private static final Color L_Q1H      = new Color(0xE74C3C); // Q1 헤더
    private static final Color L_Q2H      = new Color(0xF39C12); // Q2 헤더
    private static final Color L_Q3H      = new Color(0x2980B9); // Q3 헤더
    private static final Color L_Q4H      = new Color(0x95A5A6); // Q4 헤더
    private static final Color L_BTN      = new Color(0x4A90D9);
    private static final Color L_BTN_TXT  = Color.WHITE;

    // 다크 테마
    private static final Color D_BG        = new Color(0x141414);
    private static final Color D_SIDEBAR   = new Color(0x141414);
    private static final Color D_PANEL     = new Color(0x141414);
    private static final Color D_ACCENT    = new Color(0x7C9EFF);
    private static final Color D_TEXT      = new Color(0xE8E8F0);
    private static final Color D_SUB      = new Color(0x9CA3AF);
    private static final Color D_BORDER    = new Color(0x374151);
    private static final Color D_Q1       = new Color(0x2D1B1B);
    private static final Color D_Q2       = new Color(0x2D2210);
    private static final Color D_Q3       = new Color(0x0F1E2D);
    private static final Color D_Q4       = new Color(0x1A1A1A);
    private static final Color D_Q1H      = new Color(0xC0392B);
    private static final Color D_Q2H      = new Color(0xD68910);
    private static final Color D_Q3H      = new Color(0x1A6FA8);
    private static final Color D_Q4H      = new Color(0x555555);
    private static final Color D_BTN      = new Color(0x7C9EFF);
    private static final Color D_BTN_TXT  = new Color(0x121212);

    // 파스텔 테마
    private static final Color P_BG        = new Color(0xFDF6FF);
    private static final Color P_SIDEBAR   = new Color(0xFFF0FB);
    private static final Color P_PANEL     = new Color(0xFFFAFE);
    private static final Color P_ACCENT    = new Color(0xf2c7ee);
    private static final Color P_TEXT      = new Color(0x3D2B56);
    private static final Color P_SUB      = new Color(0x9B7DB5);
    private static final Color P_BORDER    = new Color(0xE9D5FF);
    private static final Color P_Q1       = new Color(0xffe4fb);
    private static final Color P_Q2       = new Color(0xFFF3DA);
    private static final Color P_Q3       = new Color(0xd1e1f0);
    private static final Color P_Q4       = new Color(0xe6f5df);
    private static final Color P_Q1H      = new Color(0xF472B6);
    private static final Color P_Q2H      = new Color(0xFBBF24);
    private static final Color P_Q3H      = new Color(0x60A5FA);
    private static final Color P_Q4H      = new Color(0xadc7a1);
    private static final Color P_BTN      = new Color(0xfcc5ef);
    private static final Color P_BTN_TXT  = Color.WHITE;

    // ── Getter ─────────────────────────────────────────────────────
    public static Theme getTheme()       { return currentTheme; }
    public static String getFontName()   { return currentFont; }
    public static int getFontSize()      { return currentFontSize; }

    public static void setTheme(Theme t)       { currentTheme = t; }
    public static void setFontName(String f)   { currentFont = f; }
    public static void setFontSize(int s)      { currentFontSize = s; }

    private static Color pick(Color l, Color d, Color p) {
        return switch (currentTheme) {
            case DARK   -> d;
            case PASTEL -> p;
            default     -> l;
        };
    }

    public static Color getBg()        { return pick(L_BG, D_BG, P_BG); }
    public static Color getSidebar()   { return pick(L_SIDEBAR, D_SIDEBAR, P_SIDEBAR); }
    public static Color getPanel()     { return pick(L_PANEL, D_PANEL, P_PANEL); }
    public static Color getAccent()    { return pick(L_ACCENT, D_ACCENT, P_ACCENT); }
    public static Color getText()      { return pick(L_TEXT, D_TEXT, P_TEXT); }
    public static Color getSubText()   { return pick(L_SUB, D_SUB, P_SUB); }
    public static Color getBorder()    { return pick(L_BORDER, D_BORDER, P_BORDER); }
    public static Color getQ1Bg()      { return pick(L_Q1, D_Q1, P_Q1); }
    public static Color getQ2Bg()      { return pick(L_Q2, D_Q2, P_Q2); }
    public static Color getQ3Bg()      { return pick(L_Q3, D_Q3, P_Q3); }
    public static Color getQ4Bg()      { return pick(L_Q4, D_Q4, P_Q4); }
    public static Color getQ1Header()  { return pick(L_Q1H, D_Q1H, P_Q1H); }
    public static Color getQ2Header()  { return pick(L_Q2H, D_Q2H, P_Q2H); }
    public static Color getQ3Header()  { return pick(L_Q3H, D_Q3H, P_Q3H); }
    public static Color getQ4Header()  { return pick(L_Q4H, D_Q4H, P_Q4H); }
    public static Color getButton()    { return pick(L_BTN, D_BTN, P_BTN); }
    public static Color getButtonText(){ return pick(L_BTN_TXT, D_BTN_TXT, P_BTN_TXT); }

    public static Font getFont(int style, int size) {
        String realFontName = switch (currentFont) {
            case "프리텐다드" -> "Pretendard Medium";
            case "나눔스퀘어라운드B" -> "NanumSquareRoundB";
            case "나눔고딕" -> "NanumGothic";
            case "맑은 고딕" -> "Malgun Gothic";
            case "굴림" -> "Gulim";
            case "돋움" -> "Dotum";
            case "학교안심 날개 R" -> "Hakgyoansim Nalgae R";
            default -> currentFont;
        };
        return new Font(realFontName, style, size);
    }
    public static Font getFont()       { return getFont(Font.PLAIN, currentFontSize); }
    public static Font getBoldFont()   { return getFont(Font.BOLD, currentFontSize); }
    public static Font getSmallFont()  { return getFont(Font.PLAIN, currentFontSize - 2); }
    public static Font getTitleFont()  { return getFont(Font.BOLD, currentFontSize + 4); }
}
