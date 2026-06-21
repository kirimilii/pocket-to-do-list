import java.io.*;
import java.util.*;

/**
 * 날짜별, 사분면별 할 일 목록을 파일(todo_data.txt)에 저장하고 불러우는 클래스
 * 날짜|사분면|완료여부(0 or 1)|할 일 형식으로 저장함 (예시: 2024-06-01|Q1|시험공부)
 */

public class DataManager {

    private static final String DATA_FILE = "todo_data.txt";

    // key: "yyyy-MM-dd|Q1" ~ "yyyy-MM-dd|Q4"  → List<TaskItem>
    private static final Map<String, List<TaskItem>> data = new HashMap<>();

    static { load(); }

    // 날짜+사분면 키 생성
    private static String key(String date, String quad) {
        return date + "|" + quad;
    }

    public static List<TaskItem> getTasks(String date, String quad) {
        return data.getOrDefault(key(date, quad), new ArrayList<>());
    }

    public static void addTask(String date, String quad, String task) {
        if (task == null || task.isBlank()) return;
        data.computeIfAbsent(key(date, quad), k -> new ArrayList<>())
            .add(new TaskItem(task.trim(), false));
        save();
    }

    public static void removeTask(String date, String quad, int index) {
        List<TaskItem> list = data.get(key(date, quad));
        if (list != null && index >= 0 && index < list.size()) {
            list.remove(index);
            save();
        }
    }

    public static void updateTask(String date, String quad, int index, String newTask) {
        List<TaskItem> list = data.get(key(date, quad));
        if (list != null && index >= 0 && index < list.size()) {
            list.get(index).setText(newTask.trim());
            save();
        }
    }

    // <완료 상태 토글/설정> ----------------------------
    public static void setTaskDone(String date, String quad, int index, boolean done) {
        List<TaskItem> list = data.get(key(date, quad));
        if (list != null && index >= 0 && index < list.size()) {
            list.get(index).setDone(done);
            save();
        }
    }

    // 해당 날짜에 할 일이 1개라도 있는지 확인 (캘린더 점 표시용)
    public static boolean hasAnyTask(String date) {
        for (String q : new String[]{"Q1","Q2","Q3","Q4"}) {
            List<TaskItem> list = data.get(key(date, q));
            if (list != null && !list.isEmpty()) return true;
        }
        return false;
    }

    private static void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Map.Entry<String, List<TaskItem>> entry : data.entrySet()) {
                String[] parts = entry.getKey().split("\\|");
                String date = parts[0], quad = parts[1];
                for (TaskItem item : entry.getValue()) {
                    String doneFlag = item.isDone() ? "1" : "0";
                    // 파이프 문자를 이스케이프
                    String safeText = item.getText().replace("|", "\\|");
                    pw.println(date + "|" + quad + "|" + doneFlag + "|" + safeText);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void load() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                // DATE|QUAD|DONE|TASK
                String[] parts = line.split("\\|", 4);
                if (parts.length < 4) continue;
 
                String date = parts[0];
                String quad = parts[1];
                boolean done = parts[2].equals("1");
                String task = parts[3].replace("\\|", "|");
                data.computeIfAbsent(key(date, quad), k -> new ArrayList<>())
                    .add(new TaskItem(task, done));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}